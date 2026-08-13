package se.poklone.domain;

public sealed interface TurnChoice permits CatchChoice, MoveChoice, SwitchChoice {
}
