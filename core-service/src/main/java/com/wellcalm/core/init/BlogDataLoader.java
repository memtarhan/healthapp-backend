package com.wellcalm.core.init;

import com.wellcalm.common.entity.Blog;
import com.wellcalm.core.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class BlogDataLoader implements CommandLineRunner {

    private final BlogRepository blogRepository;

    @Override
    public void run(String... args) {
        if (blogRepository.count() > 0) {
            return;
        }
        log.info("Seeding blog data...");
        seedMentalHealthBlogs();
        seedPhysicalHealthBlogs();
        seedNutritionBlogs();
        log.info("Blog data seeded: {} blogs", blogRepository.count());
    }

    private void seedMentalHealthBlogs() {
        saveBlog("ruh-sagliginda-farkindalik-kendinizi-tanimak",
                "Ruh Sağlığında Farkındalık: Kendinizi Tanımak",
                "Mental Health Awareness: Knowing Yourself",
                "Kendinizi tanımanın ruh sağlığınız üzerindeki pozitif etkilerini keşfedin. Günlük hayatta uygulayabileceğiniz basit adımlar.",
                "Discover the positive effects of knowing yourself on your mental health. Simple steps you can apply in daily life.",
                "<h2>Farkındalık Nedir?</h2><p>Farkındalık, zihinsel sağlığınızın temel taşlarından biridir. Kendinizi tanımak ve duygularınızı anlamak, daha sağlıklı bir yaşam sürmenizi sağlar.</p>",
                "<h2>What is Awareness?</h2><p>Awareness is one of the cornerstones of mental health. Knowing yourself and understanding your emotions allows you to live a healthier life.</p>",
                "https://images.unsplash.com/photo-1544027993-37dbfe43562a?w=800&h=400&fit=crop",
                Arrays.asList("Ruh Sağlığı", "Farkındalık", "Psikoloji"),
                "Dr. Ayşe Kaya", 5, "mental-health",
                LocalDateTime.of(2024, 3, 10, 10, 0));

        saveBlog("stresle-basa-cikma-stratejileri",
                "Stresle Başa Çıkma Stratejileri",
                "Stress Management Strategies",
                "Modern hayatın getirdiği stresle başa çıkmanın 5 etkili yolu ve mindfulness egzersizleri.",
                "5 effective ways to cope with the stress of modern life and mindfulness exercises.",
                "<h2>Stresle Yaşamak</h2><p>Modern hayatın getirdiği stres, doğru stratejilerle yönetilebilir. Nefes egzersizleri, meditasyon ve düzenli egzersiz bu konuda size yardımcı olabilir.</p>",
                "<h2>Living with Stress</h2><p>The stress brought by modern life can be managed with the right strategies. Breathing exercises, meditation, and regular exercise can help you.</p>",
                "https://images.unsplash.com/photo-1493836512294-502baa1986e2?w=800&h=400&fit=crop",
                Arrays.asList("Stres", "Mindfulness", "Anksiyete"),
                "Uzm. Psk. Mehmet Demir", 8, "mental-health",
                LocalDateTime.of(2024, 2, 15, 9, 30));

        saveBlog("meditasyon-ve-ic-huzuri-bulmak",
                "Meditasyon ve İç Huzuru Bulmak",
                "Meditation and Finding Inner Peace",
                "Meditasyonun faydaları ve günlük pratiğe nasıl entegre edileceği hakkında kapsamlı rehber.",
                "A comprehensive guide on the benefits of meditation and how to integrate it into daily practice.",
                "<h2>Meditasyon Nedir?</h2><p>Meditasyon, zihni sakinleştirmek ve iç huzuru bulmak için kullanılan kadim bir tekniktir. Düzenli pratikle stresinizi azaltabilir, odaklanmanızı artırabilirsiniz.</p>",
                "<h2>What is Meditation?</h2><p>Meditation is an ancient technique used to calm the mind and find inner peace. With regular practice, you can reduce your stress and improve your focus.</p>",
                "https://images.unsplash.com/photo-1506126613408-eca07ce68773?w=800&h=400&fit=crop",
                Arrays.asList("Meditasyon", "Mindfulness", "Huzur"),
                "Dr. Fatma Şahin", 6, "mental-health",
                LocalDateTime.of(2024, 1, 20, 11, 0));
    }

    private void seedPhysicalHealthBlogs() {
        saveBlog("ev-egzersizleri-rehberi",
                "Evde Egzersiz Rehberi: Başlangıç Seviyesi",
                "Home Exercise Guide: Beginner Level",
                "Ekipman gerektirmeyen, evde yapabileceğiniz etkili egzersiz programı.",
                "An effective exercise program you can do at home without any equipment.",
                "<h2>Evde Egzersiz Yapmanın Önemi</h2><p>Düzenli fiziksel aktivite hem fiziksel hem de mental sağlığınız için kritik öneme sahiptir. Evden çıkmadan da etkili bir egzersiz rutini oluşturabilirsiniz.</p>",
                "<h2>The Importance of Home Exercise</h2><p>Regular physical activity is critically important for both your physical and mental health. You can create an effective exercise routine without leaving home.</p>",
                "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=800&h=400&fit=crop",
                Arrays.asList("Egzersiz", "Sağlık", "Fitness"),
                "Fzt. Ali Yıldız", 7, "physical-health",
                LocalDateTime.of(2024, 3, 5, 8, 0));

        saveBlog("yoga-baslangic-rehberi",
                "Yoga'ya Başlangıç: İlk Adımlar",
                "Starting Yoga: First Steps",
                "Yoga pratiğine başlamak için bilmeniz gereken temel pozlar ve nefes teknikleri.",
                "Basic poses and breathing techniques you need to know to start practicing yoga.",
                "<h2>Yoga Nedir?</h2><p>Yoga, beden, zihin ve ruh sağlığını geliştirmeyi amaçlayan kadim bir pratiktir. Esneklik, denge ve güç kazanmanıza yardımcı olur.</p>",
                "<h2>What is Yoga?</h2><p>Yoga is an ancient practice aimed at improving physical, mental, and spiritual health. It helps you gain flexibility, balance, and strength.</p>",
                "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=800&h=400&fit=crop",
                Arrays.asList("Yoga", "Esneklik", "Denge"),
                "Yoga Eğt. Selin Çelik", 5, "physical-health",
                LocalDateTime.of(2024, 2, 1, 10, 0));

        saveBlog("fiziksel-aktivite-ve-mental-saglik",
                "Fiziksel Aktivite ve Mental Sağlık Bağlantısı",
                "The Connection Between Physical Activity and Mental Health",
                "Düzenli egzersizin ruh sağlığı üzerindeki bilimsel kanıtlanmış etkileri.",
                "The scientifically proven effects of regular exercise on mental health.",
                "<h2>Egzersiz ve Beyin</h2><p>Düzenli fiziksel aktivite, beynin endorfin salgılamasını teşvik eder. Bu mutluluk hormonu, stres ve anksiyeteyi azaltmaya yardımcı olur.</p>",
                "<h2>Exercise and the Brain</h2><p>Regular physical activity stimulates the brain to release endorphins. This happiness hormone helps reduce stress and anxiety.</p>",
                "https://images.unsplash.com/photo-1538805060514-97d9cc17730c?w=800&h=400&fit=crop",
                Arrays.asList("Egzersiz", "Mental Sağlık", "Bilim"),
                "Dr. Kemal Arslan", 9, "physical-health",
                LocalDateTime.of(2024, 1, 10, 9, 0));
    }

    private void seedNutritionBlogs() {
        saveBlog("saglikli-beslenme-temelleri",
                "Sağlıklı Beslenmenin Temelleri",
                "Fundamentals of Healthy Eating",
                "Dengeli bir beslenme planı oluşturmanın temel ilkeleri ve pratik ipuçları.",
                "Basic principles and practical tips for creating a balanced nutrition plan.",
                "<h2>Dengeli Beslenme Nedir?</h2><p>Dengeli beslenme; karbonhidrat, protein, yağ, vitamin ve mineralleri doğru oranlarda almanızı içerir. Bu denge, sağlığınızın temel taşıdır.</p>",
                "<h2>What is Balanced Nutrition?</h2><p>Balanced nutrition involves consuming carbohydrates, proteins, fats, vitamins, and minerals in the right proportions. This balance is the cornerstone of your health.</p>",
                "https://images.unsplash.com/photo-1490645935967-10de6ba17061?w=800&h=400&fit=crop",
                Arrays.asList("Beslenme", "Sağlık", "Diyet"),
                "Dyt. Zeynep Kara", 6, "nutrition",
                LocalDateTime.of(2024, 3, 1, 8, 0));

        saveBlog("intermittent-fasting-rehberi",
                "Aralıklı Oruç: Kapsamlı Rehber",
                "Intermittent Fasting: Comprehensive Guide",
                "Aralıklı orucun ne olduğu, nasıl yapıldığı ve bilimsel temelleri hakkında detaylı bilgi.",
                "Detailed information about what intermittent fasting is, how it works, and its scientific basis.",
                "<h2>Aralıklı Oruç Nedir?</h2><p>Aralıklı oruç, belirli saatlerde yemek yiyip belirli saatlerde aç kalma pratiğidir. En popüler yöntemi 16:8 protokolüdür.</p>",
                "<h2>What is Intermittent Fasting?</h2><p>Intermittent fasting is the practice of eating during certain hours and fasting during others. The most popular method is the 16:8 protocol.</p>",
                "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800&h=400&fit=crop",
                Arrays.asList("Oruç", "Kilo Kontrolü", "Metabolizma"),
                "Dyt. Mert Yılmaz", 10, "nutrition",
                LocalDateTime.of(2024, 2, 10, 7, 30));

        saveBlog("protein-kaynaklari-ve-onemi",
                "Protein Kaynakları ve Önemi",
                "Protein Sources and Their Importance",
                "Bitkisel ve hayvansal protein kaynaklarının karşılaştırması ve günlük ihtiyacınızı karşılamanın yolları.",
                "Comparison of plant-based and animal protein sources and ways to meet your daily needs.",
                "<h2>Protein Neden Önemli?</h2><p>Protein, kasların yapı taşıdır ve vücudunuzdaki pek çok biyolojik süreç için gereklidir. Yeterli protein alımı hem kilo kontrolü hem de kas sağlığı için kritiktir.</p>",
                "<h2>Why is Protein Important?</h2><p>Protein is the building block of muscles and is necessary for many biological processes in your body. Adequate protein intake is critical for both weight management and muscle health.</p>",
                "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800&h=400&fit=crop",
                Arrays.asList("Protein", "Kaslar", "Beslenme"),
                "Dyt. Elif Demir", 7, "nutrition",
                LocalDateTime.of(2024, 1, 5, 9, 0));
    }

    private void saveBlog(String slug, String titleTr, String titleEn,
                          String excerptTr, String excerptEn,
                          String contentTr, String contentEn,
                          String coverImage, java.util.List<String> tags,
                          String author, int readingTime, String category,
                          LocalDateTime publishedAt) {
        if (blogRepository.findBySlug(slug).isPresent()) {
            return;
        }
        Blog blog = new Blog();
        blog.setSlug(slug);
        blog.setTitleTr(titleTr);
        blog.setTitleEn(titleEn);
        blog.setExcerptTr(excerptTr);
        blog.setExcerptEn(excerptEn);
        blog.setContentTr(contentTr);
        blog.setContentEn(contentEn);
        blog.setCoverImage(coverImage);
        blog.setTags(tags);
        blog.setAuthor(author);
        blog.setReadingTime(readingTime);
        blog.setCategory(category);
        blog.setPublished(true);
        blog.setPublishedAt(publishedAt);
        blogRepository.save(blog);
    }
}
