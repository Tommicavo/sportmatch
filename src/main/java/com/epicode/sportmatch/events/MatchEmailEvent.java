package com.epicode.sportmatch.events;

import java.util.List;

public record MatchEmailEvent(List<String> recipients, String subject, String text) {
}
