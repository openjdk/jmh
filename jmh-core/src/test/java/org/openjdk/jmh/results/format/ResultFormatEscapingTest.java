/*
 * Copyright (c) 2026, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */
package org.openjdk.jmh.results.format;

import org.junit.Test;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.infra.BenchmarkParams;
import org.openjdk.jmh.infra.IterationParams;
import org.openjdk.jmh.results.AggregationPolicy;
import org.openjdk.jmh.results.BenchmarkResult;
import org.openjdk.jmh.results.IterationResult;
import org.openjdk.jmh.results.ResultRole;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.results.ScalarResult;
import org.openjdk.jmh.results.ThroughputResult;
import org.openjdk.jmh.runner.IterationType;
import org.openjdk.jmh.runner.WorkloadParams;
import org.openjdk.jmh.runner.options.TimeValue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertTrue;

/**
 * Profilers and {@link org.openjdk.jmh.results.Result} implementations supply the labels and
 * the units of secondary results, so the machine-readable formats have to escape them.
 */
public class ResultFormatEscapingTest {

    private static final String LABEL = "gc.alloc\" : {\"score\" : 0.0}, \"pwned";
    private static final String UNIT = "MB/\"sec";

    private static Collection<RunResult> results() {
        WorkloadParams ps = new WorkloadParams();
        ps.put("param0", "value0", 0);

        BenchmarkParams params = new BenchmarkParams(
                "bench",
                "org.sample.MyBench.bench_" + Mode.Throughput,
                false,
                1,
                new int[]{1},
                Collections.<String>emptyList(),
                1,
                1,
                new IterationParams(IterationType.WARMUP, 1, TimeValue.seconds(1), 1),
                new IterationParams(IterationType.MEASUREMENT, 1, TimeValue.seconds(1), 1),
                Mode.Throughput,
                ps,
                TimeUnit.SECONDS, 1,
                "javadummy",
                Collections.<String>emptyList(),
                "1.8-dummy", "DummyVM", "4711", "1.38",
                TimeValue.days(1));

        IterationResult ir = new IterationResult(params, params.getMeasurement(), null);
        ir.addResult(new ThroughputResult(ResultRole.PRIMARY, "test", 100, 1000 * 1000, TimeUnit.MILLISECONDS));
        ir.addResult(new ScalarResult(LABEL, 42, UNIT, AggregationPolicy.AVG));

        return Collections.singleton(new RunResult(params,
                Collections.singleton(new BenchmarkResult(params, Collections.singleton(ir)))));
    }

    private static String render(ResultFormatType type) throws UnsupportedEncodingException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(bos, true, "UTF-8");
        ResultFormatFactory.getInstance(type, ps).writeOut(results());
        ps.flush();
        return bos.toString("UTF-8");
    }

    @Test
    public void json() throws UnsupportedEncodingException {
        String out = render(ResultFormatType.JSON);
        assertTrue(out, out.contains("\"gc.alloc\\\" : {\\\"score\\\" : 0.0}, \\\"pwned\" : {"));
        assertTrue(out, out.contains("\"scoreUnit\" : \"MB/\\\"sec\""));
    }

    @Test
    public void csv() throws UnsupportedEncodingException {
        String out = render(ResultFormatType.CSV);
        assertTrue(out, out.contains("\"bench:gc.alloc\"\" : {\"\"score\"\" : 0.0}, \"\"pwned\""));
        assertTrue(out, out.contains("\"MB/\"\"sec\""));
    }

    @Test
    public void scsv() throws UnsupportedEncodingException {
        String out = render(ResultFormatType.SCSV);
        assertTrue(out, out.contains("\"bench:gc.alloc\"\" : {\"\"score\"\" : 0.0}, \"\"pwned\""));
        assertTrue(out, out.contains("\"MB/\"\"sec\""));
    }
}
