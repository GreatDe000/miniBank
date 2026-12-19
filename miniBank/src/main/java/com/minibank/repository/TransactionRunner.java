package com.minibank.repository;

import java.util.function.Supplier;

public interface TransactionRunner {

    <T> T inTransaction(Supplier<T> operation);

    static TransactionRunner direct() {
        return new TransactionRunner() {

            @Override
            public <T> T inTransaction(Supplier<T> operation) {
                return operation.get();
            }
        };
    }
}