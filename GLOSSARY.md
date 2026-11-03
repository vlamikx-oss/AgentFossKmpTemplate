# AgentFoss KMP Template

The shared vocabulary of the template: the parts an app is built from and how they relate.

## Structure

**Feature**:
A vertical slice of user-facing functionality, split into the four Layers.
_Avoid_: module (a feature spans several modules), screen

**Layer**:
One of a Feature's four parts: `api`, `domain`, `data`, `presentation`.
_Avoid_: tier

**Presentation layer**:
The Layer that holds a Feature's screens, ViewModels and Contracts.
_Avoid_: ui layer (`ui` names the shared core module, not a Feature Layer)

**Composition root**:
The single place that sees every Feature and assembles them into the running app.
_Avoid_: main module, root graph

## Presentation

**Contract**:
The State, Event and SideEffect types that one screen's ViewModel exchanges with its UI.
_Avoid_: MVI model, screen model

**Side effect**:
A one-off instruction from a ViewModel to its UI, such as navigate or show a snackbar. It never carries data that must survive.
_Avoid_: event (that's UI → ViewModel), action, effect

**Use case**:
Domain logic that spans several repositories or is non-trivial on its own. Code that only passes a call through to a repository is not a use case.
_Avoid_: interactor

## Releases

**Version code**:
The integer that identifies a release to stores. It always follows the version formula.
_Avoid_: build number
