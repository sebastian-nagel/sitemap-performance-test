/*
 * Copyright 2026 Crawler-Commons
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package crawlercommons.robots_tag;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class RobotsHttpHeaderParserTest extends RobotsTagParserTest {

    private static Logger LOG = LoggerFactory.getLogger(RobotsHttpHeaderParserTest.class);

    private RobotsTagParser parser = new RobotsTagParser(targetProductTokens);

    DirectiveCollection parseHttpHeader(String header) {
        parser.reset();
        parser.parse(header);
        return parser.getCollectedDirectives();
    }

    @Test
    void testEmpty() {
        assertTrue(parseHttpHeader("").isEmpty());
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/x-robots-tag-header.csv")
    void testHttpHeader(String frequency, String header) {
        DirectiveCollection directives = parseHttpHeader(header);
        if (directives.isEmpty()) {
            LOG.warn("No directives for HTTP header (f={}): {}", frequency, header);
        }
        //directives.getMap().getOrDefault(directives, null)
        // assertFalse(directives.isEmpty());
    }

}
