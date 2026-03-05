package com.f1betting.modules.events.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Session {

    private final String sessionId;
    private final int year;
    private final String country;
    private final String sessionType;
}
