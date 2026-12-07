package com.payflow.transaction.client;

import java.io.Serializable;

public record UserSummary(Long id, String name) implements Serializable { }