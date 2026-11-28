# Recipe: login and a session

The template ships no session: the sample API has no login, and code nobody runs rots (ADR-0010). This is how to add
one when your app has accounts. The code below is a sketch against the versions in `gradle/libs.versions.toml`, not
compiled code; adapt the names to your API.

## The pieces

| Piece | Where | Why there |
| :--- | :--- | :--- |
| `TokenSource`: the current tokens, and a refresh | interface in `core/network` | both HTTP clients read it, and a core module can't see a Feature |
| Ktor `Auth { bearer }` and an Apollo interceptor | `core/network` | one token source for both clients (ADR-0031) |
| Token storage in DataStore | the `auth` Feature's `data` | `data` may use `core:datastore` and `core:network` (`[AF-ARCH-04]`) |
| Login screen, logout action | the `auth` Feature's `presentation` | an ordinary Feature: `scripts/new-feature.sh auth --screen Login` |
| `SessionScope` graph extension | `app/shared` | objects that live from login to logout |
| Logout clears Room | the `auth` Feature's `data` | `data` may use `core:database` |

Add `ktor-client-auth` to the catalog for Ktor's bearer support, and record the change in an ADR.

## 1. The token source, in `core/network`

```kotlin
data class Tokens(val access: String, val refresh: String?)

/** The signed-in user's tokens. Without a session, current() is null and requests go without a header. */
interface TokenSource {
    suspend fun current(): Tokens?
    /** A new pair after the server refused [old], or null when the session is over. */
    suspend fun refresh(old: Tokens): Tokens?
}
```

Give the graph a default that has no session, `object NoTokens : TokenSource` returning null from both, and let the
`auth` Feature replace it with `@ContributesBinding(AppScope::class, replaces = [NoTokensBinding::class])`.

## 2. Both clients use it

Ktor, in `configureFrom`:

```kotlin
install(Auth) {
    bearer {
        loadTokens { tokens.current()?.let { BearerTokens(it.access, it.refresh) } }
        refreshTokens {
            val old = oldTokens ?: return@refreshTokens null
            tokens.refresh(Tokens(old.accessToken, old.refreshToken))?.let { BearerTokens(it.access, it.refresh) }
        }
        // Your API only: the image hosts must not get the token.
        sendWithoutRequest { request -> request.url.host == Url(config.restUrl).host }
    }
}
```

Apollo, in `createApolloClient`, an `HttpInterceptor` that adds the header and retries once after a 401:

```kotlin
class AuthInterceptor(private val tokens: TokenSource) : HttpInterceptor {
    override suspend fun intercept(request: HttpRequest, chain: HttpInterceptorChain): HttpResponse {
        val current = tokens.current() ?: return chain.proceed(request)
        val response = chain.proceed(request.withBearer(current.access))
        if (response.statusCode != 401) return response
        val renewed = tokens.refresh(current) ?: return response
        return chain.proceed(request.withBearer(renewed.access))
    }

    private fun HttpRequest.withBearer(token: String) =
        newBuilder().addHeader("Authorization", "Bearer $token").build()
}
```

`refresh` must be safe to call from both at once: guard it with a `Mutex` and return the newer pair when another
call has already refreshed.

## 3. Storing the tokens

Keep them in a DataStore Preferences file of their own, `session.preferences_pb`, next to the settings file, with
the same platform seam (`PlatformDataStoreBindings`, ADR-0057): the settings file holds what the user chose, and a
logout deletes this one whole. The stored names are a contract, as with settings.

- **Android:** the file is in the app's private folder, which other apps can't read. Exclude it from backups in the
  backup rules. For more, encrypt the tokens with a key in the Android Keystore.
- **Desktop:** the file is in the user's config folder, readable by that user. For more, store the refresh token in
  the system keyring (Secret Service) instead.

## 4. The session graph

Objects that only make sense while someone is signed in, such as a repository of the user's own data, live in a
graph extension that is created at login and dropped at logout. Declare the scope next to it in `app/shared`.

```kotlin
abstract class SessionScope private constructor()

@GraphExtension(SessionScope::class)
interface SessionGraph {
    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    interface Factory {
        fun createSessionGraph(@Provides userId: UserId): SessionGraph
    }
}
```

Bindings that need the user contribute to `SessionScope` instead of `AppScope`. The Composition root holds the
`SessionGraph` in state: it creates it when `AuthRepository.session()` emits a user and drops it at logout, and the
screens that need a user are entries only while it exists. ADR-0051 keeps `AppScope` the only scope until this point;
adding `SessionScope` is a decision, so amend it.

## 5. Logout

One function in the `auth` Feature's `data`, in this order:

1. Tell the server, if it has a logout endpoint, and ignore a failure: the user wants out.
2. Delete the tokens' file.
3. Clear the cache: `AppDatabase.clearAllTables()`, so the next user never sees the last one's data.
4. Emit "no session", so the Composition root drops the `SessionGraph` and shows the login screen.

## Tests

- `TokenSource` fake in `core/testing`, with tokens a test can expire.
- Ktor with `MockEngine`: a 401 then a 200 proves the refresh. `AuthInterceptor` with a fake
  `HttpInterceptorChain` that answers the same way (`QueueTestNetworkTransport` skips interceptors).
- The logout function against an in-memory database and a test DataStore file: nothing is left afterwards.
- The login screen gets `@FormFactorPreviews` and screenshots like any other.
