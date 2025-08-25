package com.example.todobot.bot;

import lombok.Getter;

@Getter
public class CommandParser {
    private final String command;
    private final String args;

    public CommandParser(String input) {
        if (input == null || input.isBlank()) {
            this.command = "";
            this.args = "";
            return;
        }

        String[] parts = input.trim().split("\\s+", 2);
        this.command = parts[0].toLowerCase();
        this.args = parts.length > 1 ? parts[1].trim() : "";
    }

}
