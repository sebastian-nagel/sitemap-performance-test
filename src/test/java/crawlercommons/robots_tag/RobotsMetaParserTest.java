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

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class RobotsMetaParserTest extends RobotsTagParserTest {

    private static Logger LOG = LoggerFactory.getLogger(RobotsMetaParserTest.class);

    private RobotsMetaParser parser = new RobotsMetaParser(targetProductTokens);

    protected DirectiveCollection parseMetatag(String metatag) {
        parser.reset();
        parser.parse(metatag);
        return parser.getCollectedDirectives();
    }

    protected DirectiveCollection parseMetatagJsoupSerialize(String metatag) {
        Document doc = Jsoup.parse(metatag);
        parser.reset();
        parser.parse(doc.toString());
        return parser.getCollectedDirectives();
    }

    protected DirectiveCollection parseMetatagJsoup(String metatag) {
        Document doc = Jsoup.parse(metatag);
        parser.reset();
        Elements metatags = doc.getElementsByTag("meta");
        if (metatags.size() == 1) {
            Element m = metatags.get(0);
            String name = m.attr("name");
            String content = m.attr("content");
            parser.parse(name, content);
        }
        return parser.getCollectedDirectives();
    }

    protected void compareJsoup(String frequency, String metatag) {
        DirectiveCollection directives = parseMetatag(metatag);
        DirectiveCollection directivesJsoup = parseMetatagJsoup(metatag);
        DirectiveCollection directivesJsoupSerialize = parseMetatagJsoupSerialize(metatag);

        if (directives.isEmpty()) {
            if (!directivesJsoup.isEmpty()) {
                // Parsing successful via Jsoup
                LOG.error("Parsing of HTML snippet failed for (f={}): {}", frequency, metatag);
            } else if (!directivesJsoupSerialize.isEmpty()) {
                // Parsing successful with re-serialized HTML snippet
                LOG.error("Parsing of HTML snippet failed for (f={}): {}", frequency, metatag);
            } else {
                LOG.warn("No directives for HTML snippet (f={}): {}", frequency, metatag);
            }
        } else {
            if (!directivesJsoup.isEmpty() && !directivesJsoup.getMap().equals(directives.getMap())) {
                LOG.error("Unexpected result for HTML snippet (f={}): {}", frequency, metatag);
                LOG.error("  {} <=> {}", directivesJsoup.getMap(), directives.getMap());
                // assertEquals(directivesJsoup.getMap(), directives.getMap());
            } else if (!directivesJsoupSerialize.isEmpty() && !directivesJsoupSerialize.getMap().equals(directives.getMap())) {
                LOG.error("Unexpected result for HTML snippet (f={}): {}", frequency, metatag);
                LOG.error("  {} <=> {}", directivesJsoup.getMap(), directives.getMap());
                // assertEquals(directivesJsoupSerialize.getMap(), directives.getMap());
            } else {
                LOG.debug("Unparseable HTML snippet (f={}): {}", frequency, metatag);
            }
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/meta_robots.csv", maxCharsPerColumn=524288)
    void testSingleLine(String frequency, String metatag) {
        compareJsoup(frequency, metatag);
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/meta_robots_multiline.csv")
    void testMultiLine(String frequency, String metatag) {
        compareJsoup(frequency, metatag);
    }
}
