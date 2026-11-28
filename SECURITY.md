# Security policy

## Reporting a vulnerability

Report it privately through GitHub: the repository's **Security** tab → **Report a vulnerability**
([direct link](../../security/advisories/new)). That is the only channel. Please don't open a public issue,
discussion or pull request about it, and don't send the report anywhere else.

A useful report says:

- which version (Android or Linux, and the release) is affected;
- what an attacker can do, and what they need first;
- how to reproduce it: steps, a proof of concept or a test.

You need a GitHub account to report privately.

## What happens next

- The maintainers confirm they received the report and work on it with you in the private advisory.
- **Coordinated disclosure, 90 days.** The fix and the advisory are published together, at the latest 90 days after
  the report, earlier when a fix ships sooner. If a fix needs more time, we agree a new date with you.
- You are credited in the advisory, unless you'd rather not be.

## Supported versions

Only the latest release gets security fixes. Update to it before reporting, if you can.

## Scope

The app's own code and how it uses its dependencies, its build and its release files. A vulnerability in a dependency
itself belongs to that project; tell us too if the app is affected.
