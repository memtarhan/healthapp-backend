package com.wellcalm.cms.init;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wellcalm.cms.entity.CmsPage;
import com.wellcalm.cms.entity.CmsSection;
import com.wellcalm.cms.entity.CmsTest;
import com.wellcalm.cms.entity.CmsVideo;
import com.wellcalm.cms.repository.CmsPageRepository;
import com.wellcalm.cms.repository.CmsSectionRepository;
import com.wellcalm.cms.repository.CmsTestRepository;
import com.wellcalm.cms.repository.CmsVideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class CmsDataLoader implements CommandLineRunner {

    private final CmsSectionRepository sectionRepo;
    private final CmsVideoRepository videoRepo;
    private final CmsTestRepository testRepo;
    private final CmsPageRepository pageRepo;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) {
        if (sectionRepo.count() == 0) {
            log.info("Seeding CMS sections...");
            seedSections();
        }
        if (videoRepo.count() == 0) {
            log.info("Seeding CMS videos...");
            seedVideos();
        }
        if (testRepo.count() == 0) {
            log.info("Seeding CMS tests...");
            seedTests();
        }
        if (pageRepo.count() == 0) {
            log.info("Seeding CMS pages...");
            seedPages();
        }
        log.info("CMS data loader completed.");
    }

    // ─── Sections ─────────────────────────────────────────────────────────────

    private void seedSections() {
        try {
            JsonNode homeData = readJson("seed/home-data.json");

            // Homepage sections — her biri home-data.json'dan ilgili node
            saveSection("homepage.hero",           toJson(homeData.get("hero")));
            saveSection("homepage.services",       toJson(homeData.get("services")));
            saveSection("homepage.how-it-works",   toJson(homeData.get("howItWorks")));
            saveSection("homepage.partners",       toJson(homeData.get("partners")));
            saveSection("homepage.testimonials",   toJson(homeData.get("testimonials")));
            saveSection("homepage.faq",            toJson(homeData.get("faq")));
            saveSection("homepage.content-library",toJson(homeData.get("contentLibrary")));
            saveSection("homepage.what-is-inside", toJson(homeData.get("exploreWellCalm")));

            // Service pages — her dosya tam olarak section içeriği
            saveSection("mental-health.general",   readRaw("seed/mental-health.json"));
            saveSection("physical-health.general", readRaw("seed/physical-health.json"));
            saveSection("nutrition.general",       readRaw("seed/nutrition.json"));
            saveSection("corporate.general",       readRaw("seed/corporate.json"));

            // Static pages
            saveSection("about",   readRaw("seed/about.json"));
            saveSection("faq",     readRaw("seed/faq-data.json"));
            saveSection("contact", readRaw("seed/contact.json"));

            log.info("Sections seeded: {}", sectionRepo.count());
        } catch (Exception e) {
            log.error("Failed to seed sections", e);
        }
    }

    // ─── Videos ───────────────────────────────────────────────────────────────

    private void seedVideos() {
        try {
            JsonNode homeData = readJson("seed/home-data.json");
            JsonNode videos = homeData.get("contentLibrary").get("videos");

            if (videos != null && videos.isArray()) {
                int order = 1;
                for (JsonNode v : videos) {
                    String titleTr = getText(v, "title", "tr");
                    String titleEn = getText(v, "title", "en");
                    String source  = getTextDirect(v, "source");
                    String type    = getTextDirect(v, "sourceType");
                    String thumb   = getTextDirect(v, "thumbnail");
                    String dur     = getTextDirect(v, "duration");

                    // Vimeo ID'sini çıkar
                    String vimeoId = "vimeo".equals(type) ? source : "000000000";

                    videoRepo.save(CmsVideo.builder()
                            .titleTr(titleTr)
                            .titleEn(titleEn)
                            .vimeoId(vimeoId)
                            .thumbnailUrl(thumb)
                            .duration(dur)
                            .category("mental-health")
                            .published(true)
                            .sortOrder(order++)
                            .build());
                }
            }

            // Tüm kategoriler için birer örnek video daha ekle
            seedExtraVideos();

            log.info("Videos seeded: {}", videoRepo.count());
        } catch (Exception e) {
            log.error("Failed to seed videos", e);
        }
    }

    private void seedExtraVideos() {
        String[][] extras = {
            {"Stres Yönetimi Teknikleri", "Stress Management Techniques", "mental-health", "1172819475", "/images/home/feature-therapy.jpg", "5:00"},
            {"Sağlıklı Beslenme Rehberi", "Healthy Eating Guide",         "nutrition",     "1172819475", "/images/home/feature-nutrition.jpg", "4:30"},
            {"Ağrı Yönetimi Egzersizleri","Pain Management Exercises",    "physical-health","1172819475","/images/home/feature-physical.jpg",  "6:15"},
            {"Meditasyon ve Farkındalık",  "Meditation and Mindfulness",  "mental-health", "1172819475", "/images/home/feature-therapy.jpg", "8:00"},
            {"Beslenme ve Bağışıklık",     "Nutrition and Immunity",      "nutrition",     "1172819475", "/images/home/feature-nutrition.jpg","3:45"},
            {"Postür Düzeltme Egzersizleri","Posture Correction Exercises","physical-health","1172819475","/images/home/feature-physical.jpg","7:20"},
        };
        int order = 2;
        for (String[] e : extras) {
            videoRepo.save(CmsVideo.builder()
                    .titleTr(e[0]).titleEn(e[1])
                    .category(e[2]).vimeoId(e[3])
                    .thumbnailUrl(e[4]).duration(e[5])
                    .published(true).sortOrder(order++)
                    .build());
        }
    }

    // ─── Tests ────────────────────────────────────────────────────────────────

    private void seedTests() {
        try {
            JsonNode root  = readJson("seed/admin-tests.json");
            JsonNode tests = root.get("tests");

            if (tests != null && tests.isArray()) {
                String[] categories = {"mental-health", "physical-health", "nutrition"};
                int idx = 0;
                for (JsonNode t : tests) {
                    String titleTr = getTextDirect(t, "title");
                    String slug    = getTextDirect(t, "slug");
                    String desc    = getTextDirect(t, "description");
                    int duration   = t.has("duration") ? t.get("duration").asInt(5) : 5;
                    boolean pub    = "published".equals(getTextDirect(t, "status"));

                    // questionsJson: questions + results
                    JsonNode questions = t.get("questions");
                    JsonNode results   = t.get("results");
                    String questionsJson = objectMapper.writeValueAsString(
                            objectMapper.createObjectNode()
                                    .set("questions", questions != null ? questions : objectMapper.createArrayNode())
                    );
                    if (results != null) {
                        JsonNode qNode = objectMapper.readTree(questionsJson);
                        ((com.fasterxml.jackson.databind.node.ObjectNode) qNode).set("results", results);
                        questionsJson = objectMapper.writeValueAsString(qNode);
                    }

                    String category = categories[idx % categories.length];
                    idx++;

                    testRepo.save(CmsTest.builder()
                            .titleTr(titleTr)
                            .titleEn(titleTr) // EN yoksa TR ile aynı
                            .slug(slug)
                            .descriptionTr(desc)
                            .descriptionEn(desc)
                            .category(category)
                            .durationMinutes(duration)
                            .questionsJson(questionsJson)
                            .published(pub)
                            .sortOrder(idx)
                            .build());
                }
            }

            log.info("Tests seeded: {}", testRepo.count());
        } catch (Exception e) {
            log.error("Failed to seed tests", e);
        }
    }

    // ─── Pages ────────────────────────────────────────────────────────────────

    private void seedPages() {
        try {
            JsonNode root  = readJson("seed/admin-pages.json");
            JsonNode pages = root.get("pages");

            if (pages != null && pages.isArray()) {
                for (JsonNode p : pages) {
                    String slug    = getTextDirect(p, "slug");
                    String title   = getTextDirect(p, "title");
                    String content = getTextDirect(p, "content");
                    String meta    = getTextDirect(p, "metaTitle");
                    String metaDesc= getTextDirect(p, "metaDescription");
                    String status  = getTextDirect(p, "status");

                    pageRepo.save(CmsPage.builder()
                            .slug(slug)
                            .titleTr(title)
                            .titleEn(title)
                            .contentTr(content)
                            .contentEn(content)
                            .metaTitleTr(meta)
                            .metaTitleEn(meta)
                            .metaDescriptionTr(metaDesc)
                            .metaDescriptionEn(metaDesc)
                            .status(status != null ? status : "published")
                            .build());
                }
            }

            log.info("Pages seeded: {}", pageRepo.count());
        } catch (Exception e) {
            log.error("Failed to seed pages", e);
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void saveSection(String key, String contentJson) {
        if (contentJson == null || contentJson.equals("null")) {
            log.warn("Skipping section '{}': content is null", key);
            return;
        }
        CmsSection section = CmsSection.builder()
                .sectionKey(key)
                .contentJson(contentJson)
                .updatedBy("system")
                .build();
        sectionRepo.save(section);
    }

    private JsonNode readJson(String path) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream is = resource.getInputStream()) {
            return objectMapper.readTree(is);
        }
    }

    private String readRaw(String path) throws Exception {
        JsonNode node = readJson(path);
        return objectMapper.writeValueAsString(node);
    }

    private String toJson(JsonNode node) {
        if (node == null) return null;
        try {
            return objectMapper.writeValueAsString(node);
        } catch (Exception e) {
            return null;
        }
    }

    private String getText(JsonNode node, String field, String lang) {
        if (node == null || !node.has(field)) return "";
        JsonNode f = node.get(field);
        return f.has(lang) ? f.get(lang).asText("") : "";
    }

    private String getTextDirect(JsonNode node, String field) {
        if (node == null || !node.has(field)) return "";
        return node.get(field).asText("");
    }
}
