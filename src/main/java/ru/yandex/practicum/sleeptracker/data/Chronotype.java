package ru.yandex.practicum.sleeptracker.data;

public enum Chronotype {
    OWL("Сова"),
    LARK("Жаворонок"),
    PIGEON("Голубь");

    private final String name;

    Chronotype(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
