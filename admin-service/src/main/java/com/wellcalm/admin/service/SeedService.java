package com.wellcalm.admin.service;

import com.wellcalm.admin.repository.*;
import com.wellcalm.common.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeedService {

    private final SessionPackageRepository sessionPackageRepository;
    private final UserRepository userRepository;
    private final ExpertRepository expertRepository;
    private final ExpertApplicationRepository expertApplicationRepository;
    private final PatientRepository patientRepository;
    private final UserSessionCreditRepository userSessionCreditRepository;
    private final SpecializationRepository specializationRepository;
    private final MatchingQuestionRepository matchingQuestionRepository;
    private final PasswordEncoder passwordEncoder;

    // ─────────────────────────────────────────────
    // SESSION PACKAGES
    // ─────────────────────────────────────────────
    @Transactional
    public Map<String, Object> seedSessionPackages() {
        sessionPackageRepository.deleteAll();
        int count = 0;
        count += createPackages(UserRole.CLINICAL_PSYCHOLOGIST,   new int[]{1,2,4,8}, new int[]{2499,2399,2299,2199}, 2499);
        count += createPackages(UserRole.PSYCHOLOGICAL_COUNSELOR, new int[]{1,2,4,8}, new int[]{1999,1899,1799,1699}, 1999);
        count += createPackages(UserRole.DIETITIAN,               new int[]{1,2,4,8}, new int[]{1499,1399,1299,1199}, 1499);
        count += createPackages(UserRole.PHYSIOTHERAPIST,         new int[]{1,2,4,8}, new int[]{1799,1699,1599,1499}, 1799);
        log.info("Seeded {} session packages", count);
        return Map.of("success", true, "packagesCreated", count);
    }

    private int createPackages(UserRole role, int[] sessions, int[] prices, int originalPrice) {
        int count = 0;
        for (int i = 0; i < sessions.length; i++) {
            int s = sessions[i];
            SessionPackage pkg = new SessionPackage();
            pkg.setName(s + " Seans" + (s > 1 ? " Paketi" : ""));
            pkg.setDescription(role.name() + " için " + s + " seanslık paket");
            pkg.setExpertType(role);
            pkg.setSessionCount(s);
            pkg.setPrice(BigDecimal.valueOf(prices[i]).multiply(BigDecimal.valueOf(s)));
            pkg.setPricePerSession(BigDecimal.valueOf(prices[i]));
            pkg.setOriginalPricePerSession(s > 1 ? BigDecimal.valueOf(originalPrice) : null);
            pkg.setDurationDays(365);
            pkg.setActive(true);
            pkg.setIsPopular(s == 4);
            pkg.setSortOrder(i);
            sessionPackageRepository.save(pkg);
            count++;
        }
        return count;
    }

    // ─────────────────────────────────────────────
    // SPECIALIZATIONS
    // ─────────────────────────────────────────────
    @Transactional
    public Map<String, Object> seedSpecializations() {
        String[][] data = {
            // clinical_psychologist
            {"Anksiyete",                       "clinical_psychologist"},
            {"Depresyon",                       "clinical_psychologist"},
            {"Travma Terapisi",                 "clinical_psychologist"},
            {"BDT (Bilişsel Davranışçı Terapi)","clinical_psychologist"},
            {"Aile Terapisi",                   "clinical_psychologist"},
            {"Çift Terapisi",                   "clinical_psychologist"},
            {"Çocuk ve Ergen Terapisi",         "clinical_psychologist"},
            {"OKB (Obsesif Kompulsif Bozukluk)","clinical_psychologist"},
            {"TSSB",                            "clinical_psychologist"},
            {"Kişilik Bozuklukları",            "clinical_psychologist"},
            {"Yeme Bozuklukları",               "clinical_psychologist"},
            {"Bağımlılık Terapisi",             "clinical_psychologist"},
            // psychological_counselor
            {"Kariyer Danışmanlığı",            "psychological_counselor"},
            {"Stres Yönetimi",                  "psychological_counselor"},
            {"İlişki Danışmanlığı",             "psychological_counselor"},
            {"Kişisel Gelişim",                 "psychological_counselor"},
            {"Yas Danışmanlığı",                "psychological_counselor"},
            {"Çatışma Çözümü",                  "psychological_counselor"},
            {"İletişim Becerileri",             "psychological_counselor"},
            {"Özgüven Geliştirme",              "psychological_counselor"},
            {"Akademik Danışmanlık",            "psychological_counselor"},
            {"Motivasyon Koçluğu",              "psychological_counselor"},
            // dietitian
            {"Kilo Yönetimi",                   "dietitian"},
            {"Sporcu Beslenmesi",               "dietitian"},
            {"Çocuk Beslenmesi",                "dietitian"},
            {"Diyabet Diyeti",                  "dietitian"},
            {"Vejetaryen/Vegan Beslenme",       "dietitian"},
            {"Gebelik Beslenmesi",              "dietitian"},
            {"Yaşlı Beslenmesi",                "dietitian"},
            {"Gıda Alerjileri",                 "dietitian"},
            {"Metabolik Hastalıklar",           "dietitian"},
            {"Detoks Programları",              "dietitian"},
            // physiotherapist
            {"Ortopedik Rehabilitasyon",        "physiotherapist"},
            {"Spor Yaralanmaları",              "physiotherapist"},
            {"Manuel Terapi",                   "physiotherapist"},
            {"Nörolojik Rehabilitasyon",        "physiotherapist"},
            {"Postür Bozuklukları",             "physiotherapist"},
            {"Omurga Sağlığı",                  "physiotherapist"},
            {"Eklem Rehabilitasyonu",           "physiotherapist"},
            {"Geriatrik Fizyoterapi",           "physiotherapist"},
            {"Pediatrik Fizyoterapi",           "physiotherapist"},
            {"Kardiyopulmoner Rehabilitasyon",  "physiotherapist"},
        };

        int created = 0;
        for (String[] row : data) {
            if (!specializationRepository.existsByNameAndCategory(row[0], row[1])) {
                Specialization s = new Specialization();
                s.setName(row[0]);
                s.setCategory(row[1]);
                s.setActive(true);
                specializationRepository.save(s);
                created++;
            }
        }
        log.info("Seeded {} specializations", created);
        return Map.of("success", true, "specializationsCreated", created);
    }

    // ─────────────────────────────────────────────
    // EXPERTS  (2 per specialty)
    // ─────────────────────────────────────────────
    @Transactional
    public Map<String, Object> seedExperts() {
        // [name, email, phone, role, title, bio, licenseNo, spec1, spec2, spec3]
        String[][] experts = {
            // Clinical Psychologists
            {"Dr. Aylin Çetin",        "aylin.cetin@email.com",       "+90 532 111 0001", "CLINICAL_PSYCHOLOGIST",
             "Klinik Psikolog",        "Anksiyete ve depresyon tedavisinde uzman",        "PSK-001",
             "Anksiyete", "Depresyon", "BDT (Bilişsel Davranışçı Terapi)"},

            {"Dr. Zeynep Demir",       "zeynep.demir@email.com",      "+90 535 444 0004", "CLINICAL_PSYCHOLOGIST",
             "Çocuk ve Ergen Psikoloğu","Çocuk-ergen psikolojisi ve travma terapisinde 10 yıllık deneyim","PSK-004",
             "Çocuk ve Ergen Terapisi","Aile Terapisi","Travma Terapisi"},

            // Psychological Counselors
            {"Uzm. Mehmet Kaya",       "mehmet.kaya.pd@email.com",    "+90 532 222 0016", "PSYCHOLOGICAL_COUNSELOR",
             "Psikolojik Danışman",    "Kariyer danışmanlığı ve kişisel gelişim",         "PDN-001",
             "Kariyer Danışmanlığı","Kişisel Gelişim","Motivasyon Koçluğu"},

            {"Uzm. Selin Aydın",       "selin.aydin.pd@email.com",    "+90 533 333 0017", "PSYCHOLOGICAL_COUNSELOR",
             "Eğitim Psikoloğu",       "Okul psikolojisi ve iletişim becerileri",         "PDN-002",
             "Akademik Danışmanlık","Stres Yönetimi","İletişim Becerileri"},

            // Dietitians
            {"Uzm. Dt. Burcu Arslan",  "burcu.arslan@email.com",      "+90 536 555 0005", "DIETITIAN",
             "Sporcu Beslenmesi Uzmanı","Sporcu beslenmesi ve performans diyetleri",      "DYT-005",
             "Sporcu Beslenmesi","Kilo Yönetimi","Detoks Programları"},

            {"Uzm. Dt. Ali Öztürk",    "ali.ozturk.dt@email.com",     "+90 539 888 0008", "DIETITIAN",
             "Diyabet Uzmanı",         "Diyabet ve metabolik hastalıklarda beslenme",     "DYT-008",
             "Diyabet Diyeti","Metabolik Hastalıklar","Gıda Alerjileri"},

            // Physiotherapists
            {"Fzt. Mehmet Koç",        "mehmet.koc@email.com",        "+90 534 333 0003", "PHYSIOTHERAPIST",
             "Ortopedik Fizyoterapist","Ortopedik rehabilitasyon uzmanı",                 "FZT-003",
             "Ortopedik Rehabilitasyon","Omurga Sağlığı","Eklem Rehabilitasyonu"},

            {"Fzt. Esra Güneş",        "esra.gunes.fzt@email.com",    "+90 540 999 0009", "PHYSIOTHERAPIST",
             "Spor Fizyoterapisti",    "Spor yaralanmaları ve rehabilitasyon",            "FZT-009",
             "Spor Yaralanmaları","Manuel Terapi","Postür Bozuklukları"},
        };

        // Build specialization map by name for fast lookup
        Map<String, Specialization> specMap = specializationRepository.findAll()
                .stream().collect(Collectors.toMap(Specialization::getName, s -> s, (a, b) -> a));

        int count = 0;
        for (String[] d : experts) {
            if (userRepository.findByEmail(d[1]).isPresent()) {
                log.info("Expert already exists: {}", d[1]);
                continue;
            }

            // 1. ExpertApplication (apply aşaması)
            ExpertApplication application = new ExpertApplication();
            application.setFullName(d[0]);
            application.setEmail(d[1]);
            application.setPhone(d[2]);
            application.setRole(UserRole.valueOf(d[3]));
            application.setTitle(d[4]);
            application.setBio(d[5]);
            application.setLicenseNumber(d[6]);
            application.setSpecialization(d[4]);
            application.setStatus(ApplicationStatus.PENDING);
            application.setCreatedAt(LocalDateTime.now());
            application = expertApplicationRepository.save(application);

            // 2. User (approve aşaması)
            User user = new User();
            user.setFullName(d[0]);
            user.setEmail(d[1]);
            user.setPhone(d[2]);
            user.setRole(UserRole.valueOf(d[3]));
            user.setPassword(passwordEncoder.encode("Expert123!"));
            user.setEmailVerified(true);
            user = userRepository.save(user);

            // 3. Expert profili
            Expert expert = new Expert();
            expert.setUser(user);
            expert.setBio(d[5]);
            expert.setLicenseNumber(d[6]);
            expert.setSessionDurationMinutes(50);
            expert.setHourlyRate(BigDecimal.valueOf(500));
            expert.setApproved(true);
            expert.setActive(true);

            // 4. Specialization bağlantısı (d[7], d[8], d[9])
            List<Specialization> specs = new ArrayList<>();
            for (int i = 7; i < d.length; i++) {
                Specialization sp = specMap.get(d[i]);
                if (sp != null) specs.add(sp);
            }
            expert.setExpertSpecializations(specs);
            expertRepository.save(expert);

            // 5. Application'ı APPROVED olarak güncelle
            application.setStatus(ApplicationStatus.APPROVED);
            application.setHourlyRate(BigDecimal.valueOf(500));
            application.setReviewedAt(LocalDateTime.now());
            expertApplicationRepository.save(application);

            count++;
            log.info("Created expert via apply/approve: {} with {} specializations", d[0], specs.size());
        }

        return Map.of("success", true, "expertsCreated", count);
    }

    // ─────────────────────────────────────────────
    // PATIENTS  (2 patients)
    // ─────────────────────────────────────────────
    @Transactional
    public Map<String, Object> seedPatients() {
        String[][] patients = {
            {"Ayşe Demir",   "ayse.demir@email.com",   "+90 533 200 0002"},
            {"Ahmet Yılmaz", "ahmet.yilmaz@email.com", "+90 532 100 0001"},
        };

        int count = 0;
        for (String[] d : patients) {
            User user;
            var existing = userRepository.findByEmail(d[1]);
            if (existing.isPresent()) {
                user = existing.get();
            } else {
                user = new User();
                user.setFullName(d[0]);
                user.setEmail(d[1]);
                user.setPhone(d[2]);
                user.setRole(UserRole.PATIENT);
                user.setPassword(passwordEncoder.encode("Patient123!"));
                user = userRepository.save(user);
                log.info("Created patient: {}", d[0]);
            }

            final User finalUser = user;
            boolean isNew = patientRepository.findByUserId(user.getId()).isEmpty();
            Patient patient = patientRepository.findByUserId(user.getId()).orElseGet(() -> {
                Patient p = new Patient();
                p.setUser(finalUser);
                return patientRepository.save(p);
            });
            if (isNew) count++;

            if (userSessionCreditRepository.findByUserId(user.getId()).isEmpty()) {
                UserSessionCredit credit = new UserSessionCredit();
                credit.setUser(user);
                credit.setPatient(patient);
                credit.setClinicalPsychologistSessions(4);
                credit.setPsychologicalCounselorSessions(2);
                credit.setDietitianSessions(2);
                credit.setPhysiotherapistSessions(2);
                credit.setTotalSessionsPurchased(10);
                credit.setTotalSessionsUsed(0);
                userSessionCreditRepository.save(credit);
            }
        }
        return Map.of("success", true, "patientsCreated", count);
    }

    // ─────────────────────────────────────────────
    // MATCHING QUESTIONS
    // ─────────────────────────────────────────────
    @Transactional
    public Map<String, Object> seedMatchingQuestions() {
        matchingQuestionRepository.deleteAll();

        Map<String, Specialization> sm = specializationRepository.findAll()
                .stream().collect(Collectors.toMap(Specialization::getName, s -> s, (a, b) -> a));

        int count = 0;

        // ── KLİNİK PSİKOLOG ───────────────────────────────────────────────────
        count += createQuestion("CLINICAL_PSYCHOLOGIST", 1, "SINGLE",
            "Hangi konuda destek almak istiyorsunuz?",
            "Size en uygun klinik psikoloğu bulmamıza yardımcı olacak.", null,
            new String[][]{
                {"Kaygı ve panik ataklar",              "anxiety",     "Anksiyete"},
                {"Depresyon ve mutsuzluk",              "depression",  "Depresyon"},
                {"Travma veya kayıp",                   "trauma",      "Travma Terapisi","TSSB"},
                {"Çocuğum/ergen için destek",           "child",       "Çocuk ve Ergen Terapisi"},
                {"Aile veya çift ilişkileri",           "family",      "Aile Terapisi","Çift Terapisi"},
                {"Bağımlılık",                          "addiction",   "Bağımlılık Terapisi"},
                {"Tekrarlayan düşünceler/davranışlar",  "ocd",         "OKB (Obsesif Kompulsif Bozukluk)"},
                {"Kişilik ve kimlik sorunları",         "personality", "Kişilik Bozuklukları"},
            }, sm);

        count += createQuestion("CLINICAL_PSYCHOLOGIST", 2, "SINGLE",
            "Terapi yaklaşımı tercihiniz nedir?",
            "Farklı terapistler farklı yaklaşımlar uygular.", null,
            new String[][]{
                {"Düşünce ve davranışlarımı değiştirmek",  "bdt",    "BDT (Bilişsel Davranışçı Terapi)"},
                {"Aile ve çift ilişkilerini iyileştirmek", "family", "Aile Terapisi","Çift Terapisi"},
                {"Geçmiş deneyimleri işlemek",             "trauma", "Travma Terapisi","TSSB"},
                {"Fark etmiyorum, uzmana bırakıyorum",     "any"},
            }, sm);

        count += createQuestion("CLINICAL_PSYCHOLOGIST", 3, "MULTIPLE",
            "Yaşadığınız belirtiler nelerdir?",
            "Birden fazla seçenek işaretleyebilirsiniz.", 3,
            new String[][]{
                {"Uyku sorunları",           "sleep",    "Anksiyete","Depresyon"},
                {"Yoğun endişe/kaygı",       "anxiety",  "Anksiyete"},
                {"Mutsuzluk/çökkünlük",      "sadness",  "Depresyon"},
                {"Takıntılı düşünceler",     "ocd",      "OKB (Obsesif Kompulsif Bozukluk)"},
                {"Yeme sorunları",           "eating",   "Yeme Bozuklukları"},
                {"Öfke kontrolü güçlüğü",   "anger",    "Kişilik Bozuklukları"},
                {"Alkol/madde kullanımı",    "addiction","Bağımlılık Terapisi"},
                {"Geçmişe takılı kalmak",   "ptsd",     "TSSB","Travma Terapisi"},
            }, sm);

        count += createQuestion("CLINICAL_PSYCHOLOGIST", 4, "SINGLE",
            "Daha önce psikolojik destek aldınız mı?",
            null, null,
            new String[][]{
                {"Hayır, ilk kez başvuruyorum",          "never"},
                {"Evet, faydalı oldu, devam etmek istiyorum", "yes_good"},
                {"Evet, ama yeterli bulmadım",           "yes_bad"},
            }, sm);

        // ── PSİKOLOJİK DANIŞMAN ──────────────────────────────────────────────
        count += createQuestion("PSYCHOLOGICAL_COUNSELOR", 1, "SINGLE",
            "Hangi konuda destek almak istiyorsunuz?",
            "Size en uygun psikolojik danışmanı bulmamıza yardımcı olacak.", null,
            new String[][]{
                {"Kariyer ve iş hayatı",           "career",  "Kariyer Danışmanlığı","Motivasyon Koçluğu"},
                {"İlişkiler ve aile",               "relation","İlişki Danışmanlığı","Çatışma Çözümü"},
                {"Kişisel gelişim ve özgüven",      "selfdev", "Kişisel Gelişim","Özgüven Geliştirme"},
                {"Stres ve tükenmişlik",            "stress",  "Stres Yönetimi"},
                {"Yas ve kayıp",                   "grief",   "Yas Danışmanlığı"},
                {"Eğitim ve akademik başarı",       "academic","Akademik Danışmanlık"},
                {"İletişim ve sosyal ilişkiler",    "comm",    "İletişim Becerileri","Çatışma Çözümü"},
            }, sm);

        count += createQuestion("PSYCHOLOGICAL_COUNSELOR", 2, "MULTIPLE",
            "Hangi yaşam alanında zorluk yaşıyorsunuz?",
            "Birden fazla seçebilirsiniz.", 2,
            new String[][]{
                {"İş / kariyer",             "work",    "Kariyer Danışmanlığı"},
                {"Aile ilişkileri",          "family",  "İlişki Danışmanlığı","Çatışma Çözümü"},
                {"Sosyal hayat",             "social",  "İletişim Becerileri","Özgüven Geliştirme"},
                {"Okul / eğitim",            "school",  "Akademik Danışmanlık"},
                {"Kendimi tanıma / anlam",   "self",    "Kişisel Gelişim","Motivasyon Koçluğu"},
            }, sm);

        // ── DİYETİSYEN ───────────────────────────────────────────────────────
        count += createQuestion("DIETITIAN", 1, "SINGLE",
            "Beslenme programından beklentiniz nedir?",
            "Size en uygun diyetisyeni bulmamıza yardımcı olacak.", null,
            new String[][]{
                {"Kilo vermek veya almak",              "weight",  "Kilo Yönetimi"},
                {"Spor performansını artırmak",         "sport",   "Sporcu Beslenmesi"},
                {"Sağlıklı beslenme alışkanlığı",       "healthy", "Kilo Yönetimi","Detoks Programları"},
                {"Hastalığımı yönetmek",                "disease", "Diyabet Diyeti","Metabolik Hastalıklar"},
                {"Hamilelik / emzirme dönemi",          "pregnancy","Gebelik Beslenmesi"},
                {"Vejetaryen / vegan beslenme",         "vegan",   "Vejetaryen/Vegan Beslenme"},
                {"Çocuğum için beslenme planı",         "child",   "Çocuk Beslenmesi"},
            }, sm);

        count += createQuestion("DIETITIAN", 2, "MULTIPLE",
            "Sağlık durumunuz hakkında bilgi verir misiniz?",
            "Birden fazla seçenek işaretleyebilirsiniz.", 3,
            new String[][]{
                {"Diyabet / insülin direnci",    "diabetes",  "Diyabet Diyeti","Metabolik Hastalıklar"},
                {"Gıda alerjim var",             "allergy",   "Gıda Alerjileri"},
                {"Aktif sporcu / fitness",       "sport",     "Sporcu Beslenmesi"},
                {"Hamile veya emziriyorum",      "pregnancy", "Gebelik Beslenmesi"},
                {"Yaşlı / kronik hastalık",      "elderly",   "Yaşlı Beslenmesi","Metabolik Hastalıklar"},
                {"Çocuğum için",                 "child",     "Çocuk Beslenmesi"},
                {"Özel bir durumum yok",         "none",      "Kilo Yönetimi"},
            }, sm);

        // ── FİZYOTERAPİST ────────────────────────────────────────────────────
        count += createQuestion("PHYSIOTHERAPIST", 1, "SINGLE",
            "Fizyoterapi almak isteme nedeniniz nedir?",
            "Size en uygun fizyoterapisti bulmamıza yardımcı olacak.", null,
            new String[][]{
                {"Spor yaralanması",                       "sport",   "Spor Yaralanmaları","Manuel Terapi"},
                {"Bel / boyun / sırt ağrısı",             "back",    "Omurga Sağlığı","Postür Bozuklukları"},
                {"Ameliyat sonrası rehabilitasyon",        "surgery", "Ortopedik Rehabilitasyon","Eklem Rehabilitasyonu"},
                {"Nörolojik rahatsızlık (felç, MS vb.)",  "neuro",   "Nörolojik Rehabilitasyon"},
                {"Postür / duruş bozukluğu",              "posture", "Postür Bozuklukları","Omurga Sağlığı"},
                {"Eklem ağrısı / artrit",                 "joint",   "Eklem Rehabilitasyonu","Ortopedik Rehabilitasyon"},
                {"Çocuğum için",                          "child",   "Pediatrik Fizyoterapi"},
                {"Yaşlılık / hareket kısıtlılığı",        "elderly", "Geriatrik Fizyoterapi"},
                {"Kalp / akciğer rahatsızlığı",           "cardio",  "Kardiyopulmoner Rehabilitasyon"},
            }, sm);

        count += createQuestion("PHYSIOTHERAPIST", 2, "SINGLE",
            "Ne kadar süredir bu sorunu yaşıyorsunuz?",
            null, null,
            new String[][]{
                {"1 haftadan az",               "acute"},
                {"1–4 hafta",                   "subacute"},
                {"1–3 ay",                      "chronic_early"},
                {"3 aydan fazla (kronik)",      "chronic", "Ortopedik Rehabilitasyon","Eklem Rehabilitasyonu"},
            }, sm);

        count += createQuestion("PHYSIOTHERAPIST", 3, "MULTIPLE",
            "Hangi vücut bölgesi etkileniyor?",
            "Birden fazla seçebilirsiniz.", 3,
            new String[][]{
                {"Boyun / omuz",            "neck",   "Omurga Sağlığı","Manuel Terapi"},
                {"Bel / sırt",             "back",   "Omurga Sağlığı","Postür Bozuklukları"},
                {"Diz / bacak",            "knee",   "Eklem Rehabilitasyonu","Spor Yaralanmaları"},
                {"El / kol / dirsek",      "arm",    "Eklem Rehabilitasyonu","Ortopedik Rehabilitasyon"},
                {"Tüm vücut / genel",      "full",   "Kardiyopulmoner Rehabilitasyon","Nörolojik Rehabilitasyon"},
            }, sm);

        log.info("Seeded {} matching questions", count);
        return Map.of("success", true, "questionsCreated", count);
    }

    /**
     * Creates a MatchingQuestion with its options.
     * options format: {label, value, spec1?, spec2?, ...}
     */
    private int createQuestion(String serviceType, int order, String type,
                               String title, String description, Integer maxSelections,
                               String[][] options, Map<String, Specialization> specMap) {
        MatchingQuestion q = new MatchingQuestion();
        q.setServiceType(serviceType);
        q.setOrderIndex(order);
        q.setQuestionType(type);
        q.setTitle(title);
        q.setDescription(description);
        q.setIsRequired(true);
        q.setIsActive(true);
        q.setCanSkip(false);
        q.setMaxSelections(maxSelections);

        List<MatchingQuestionOption> optList = new ArrayList<>();
        for (int i = 0; i < options.length; i++) {
            String[] o = options[i];
            MatchingQuestionOption opt = new MatchingQuestionOption();
            opt.setQuestion(q);
            opt.setLabel(o[0]);
            opt.setOptionValue(o[1]);
            opt.setOrderIndex(i + 1);

            List<Specialization> specs = new ArrayList<>();
            for (int j = 2; j < o.length; j++) {
                Specialization sp = specMap.get(o[j]);
                if (sp != null) specs.add(sp);
            }
            opt.setSpecializations(specs);
            optList.add(opt);
        }

        q.setOptions(optList);
        matchingQuestionRepository.save(q);
        return 1;
    }

    // ─────────────────────────────────────────────
    // SEED ALL
    // ─────────────────────────────────────────────
    @Transactional
    public Map<String, Object> seedAll() {
        Map<String, Object> packages        = seedSessionPackages();
        Map<String, Object> specializations = seedSpecializations();
        Map<String, Object> experts         = seedExperts();
        Map<String, Object> patients        = seedPatients();
        Map<String, Object> questions       = seedMatchingQuestions();

        return Map.of(
            "success",               true,
            "packagesCreated",       packages.get("packagesCreated"),
            "specializationsCreated",specializations.get("specializationsCreated"),
            "expertsCreated",        experts.get("expertsCreated"),
            "patientsCreated",       patients.get("patientsCreated"),
            "questionsCreated",      questions.get("questionsCreated")
        );
    }
}
