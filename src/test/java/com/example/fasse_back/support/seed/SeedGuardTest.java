package com.example.fasse_back.support.seed;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SeedGuardTest {

    @Test
    void isConfirmed_onlyWithYes() {
        assertThat(SeedGuard.isConfirmed(new String[] { "yes" })).isTrue();
        assertThat(SeedGuard.isConfirmed(new String[] { "" })).isFalse();
        assertThat(SeedGuard.isConfirmed(new String[] { "YES" })).isFalse();
        assertThat(SeedGuard.isConfirmed(new String[] { "true" })).isFalse();
        assertThat(SeedGuard.isConfirmed(new String[0])).isFalse();
        assertThat(SeedGuard.isConfirmed(null)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "jdbc:postgresql://localhost:5432/fasse, localhost, fasse",
            "jdbc:postgresql://localhost:5432/fasse?ssl=false, localhost, fasse",
            "jdbc:postgresql://localhost/fasse, localhost, fasse",
            "jdbc:postgresql://LOCALHOST:5432/fasse, LOCALHOST, fasse",
            "jdbc:postgresql://127.0.0.1:5432/fasse_dev, 127.0.0.1, fasse_dev",
            "jdbc:postgresql://[::1]:5432/fasse, ::1, fasse",
    })
    void localTarget_acceptsLocalHosts(String url, String host, String database) {
        assertThat(SeedGuard.localTarget(url)).contains(new SeedGuard.Target(host, database));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "jdbc:postgresql://fasse-stg.cluster-xxxx.ap-northeast-1.rds.amazonaws.com:5432/fasse",
            "jdbc:postgresql://192.168.0.10:5432/fasse",
            "jdbc:postgresql://localhost.example.com:5432/fasse",
            "jdbc:postgresql://[2001:db8::1]:5432/fasse",
    })
    void localTarget_rejectsRemoteHosts(String url) {
        assertThat(SeedGuard.localTarget(url)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "jdbc:mysql://localhost:3306/fasse",
            "jdbc:postgresql:fasse",
            "jdbc:postgresql://localhost,remote-host:5432/fasse",
            "jdbc:postgresql://localhost:5432",
            "localhost:5432/fasse",
    })
    void localTarget_rejectsUnparsableUrls(String url) {
        assertThat(SeedGuard.localTarget(url)).isEmpty();
    }

    @Test
    void parse_extractsHostAndDatabaseWithoutParameters() {
        assertThat(SeedGuard.parse("jdbc:postgresql://db.example.com:5432/fasse?user=admin&password=secret"))
                .contains(new SeedGuard.Target("db.example.com", "fasse"));
    }
}
