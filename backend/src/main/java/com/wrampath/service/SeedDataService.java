package com.wrampath.service;

import com.wrampath.entity.*;
import com.wrampath.repository.FounderRepository;
import com.wrampath.repository.StartupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class SeedDataService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataService.class);

    private final StartupRepository startupRepository;
    private final FounderRepository founderRepository;

    public SeedDataService(StartupRepository startupRepository, FounderRepository founderRepository) {
        this.startupRepository = startupRepository;
        this.founderRepository = founderRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (startupRepository.count() > 0) {
            return;
        }
        log.info("Seeding 32 curated Indian startups and 34 founder profiles...");
        LocalDate verifiedDate = LocalDate.of(2026, 12, 1);

        seed("Razorpay", "https://razorpay.com", "FinTech",
                "Full-stack payments and business banking platform enabling Indian businesses to accept, process, and disburse payments.",
                "Bengaluru", 2014, "1000+", "Growth / Late Stage",
                "https://razorpay.com/jobs/", "https://www.linkedin.com/company/razorpay/", "https://razorpay.com/about/",
                verifiedDate, List.of("Java", "Go", "React", "Kubernetes", "MySQL", "AWS"),
                List.of(
                        new FSeed("Harshil Mathur", "CEO & Co-founder",
                                "IIT Roorkee alumnus; started Razorpay to simplify online payments for Indian startups.",
                                "Previously worked at Schlumberger before co-founding Razorpay in 2014 (YC W15).",
                                "https://www.linkedin.com/in/harshilmathur/", "https://razorpay.com/about/",
                                List.of("FinTech", "Payments", "Product Strategy", "Java", "System Design")),
                        new FSeed("Shashank Kumar", "MD & Co-founder",
                                "IIT Roorkee computer science alumnus focused on payment infrastructure and engineering.",
                                "Previously software engineer at Microsoft before co-founding Razorpay.",
                                "https://www.linkedin.com/in/shashankrazorpay/", "https://razorpay.com/about/",
                                List.of("Java", "Go", "Distributed Systems", "Payments", "AWS"))
                ));

        seed("Postman", "https://www.postman.com", "Developer Tools",
                "API platform for building, testing, documenting, and collaborating on APIs across engineering teams globally.",
                "Bengaluru", 2014, "1000+", "Growth / Late Stage",
                "https://www.postman.com/company/careers/", "https://www.linkedin.com/company/postman-platform/", "https://www.postman.com/company/about-postman/",
                verifiedDate, List.of("JavaScript", "Node.js", "React", "TypeScript", "AWS", "Microservices"),
                List.of(new FSeed("Abhinav Asthana", "CEO & Co-founder",
                        "BITS Pilani alumnus; created Postman as a side project to simplify API debugging.",
                        "Previously co-founded TeliportMe and worked at Yahoo before founding Postman.",
                        "https://www.linkedin.com/in/abhinav-asthana/", "https://www.postman.com/company/about-postman/",
                        List.of("JavaScript", "Node.js", "API Design", "Developer Tools", "React"))));

        seed("BrowserStack", "https://www.browserstack.com", "Developer Tools",
                "Cloud web and mobile testing platform providing instant access to real browsers and devices for engineering teams.",
                "Mumbai", 2011, "1000+", "Growth / Late Stage",
                "https://www.browserstack.com/careers", "https://www.linkedin.com/company/browserstack/", "https://www.browserstack.com/company",
                verifiedDate, List.of("Ruby", "Go", "React", "Docker", "Kubernetes", "AWS"),
                List.of(new FSeed("Ritesh Arora", "CEO & Co-founder",
                        "IIT Bombay computer science alumnus building developer testing infrastructure.",
                        "Co-founded BrowserStack in Mumbai in 2011; previously built QuarkBase.",
                        "https://www.linkedin.com/in/aroraritesh/", "https://www.browserstack.com/company",
                        List.of("Developer Tools", "Cloud Infrastructure", "Ruby", "Go", "Docker"))));

        seed("Freshworks", "https://www.freshworks.com", "SaaS",
                "Cloud-based customer engagement, CRM, and IT service management software built for businesses of all sizes.",
                "Chennai", 2010, "1000+", "Public (NASDAQ: FRSH)",
                "https://www.freshworks.com/company/careers/", "https://www.linkedin.com/company/freshworks-inc/", "https://www.freshworks.com/company/about/",
                verifiedDate, List.of("Java", "Ruby", "React", "MySQL", "Kafka", "AWS"),
                List.of(new FSeed("Girish Mathrubootham", "Executive Chairman & Co-founder",
                        "SASTRA University and University of Madras alumnus; built global SaaS from Chennai.",
                        "Former VP of Product Management at Zoho (ManageEngine) before founding Freshworks.",
                        "https://www.linkedin.com/in/girish1/", "https://www.freshworks.com/company/about/",
                        List.of("SaaS", "Product Management", "Java", "Enterprise Software"))));

        seed("Zoho Corporation", "https://www.zoho.com", "Enterprise Software",
                "Global suite of cloud software applications covering CRM, finance, HR, workplace productivity, and developer tools.",
                "Chennai", 1996, "1000+", "Bootstrapped",
                "https://www.zoho.com/careers/", "https://www.linkedin.com/company/zoho/", "https://www.zoho.com/aboutus.html",
                verifiedDate, List.of("Java", "C++", "JavaScript", "MySQL", "Linux"),
                List.of(new FSeed("Sridhar Vembu", "Co-founder",
                        "IIT Madras and Princeton University PhD alumnus championing rural engineering hubs.",
                        "Worked at Qualcomm before founding AdventNet (later Zoho Corporation) in 1996.",
                        "https://www.linkedin.com/in/sridhar-vembu-zoho/", "https://www.zoho.com/aboutus.html",
                        List.of("Enterprise Software", "SaaS", "Java", "System Design", "Linux"))));

        seed("Zerodha", "https://zerodha.com", "FinTech",
                "Technology-first Indian retail stockbroker and wealth platform offering equity, derivatives, and mutual fund investing.",
                "Bengaluru", 2010, "1000+", "Bootstrapped",
                "https://zerodha.com/careers/", "https://www.linkedin.com/company/zerodha/", "https://zerodha.com/about/",
                verifiedDate, List.of("Go", "Python", "Vue.js", "PostgreSQL", "Redis"),
                List.of(new FSeed("Nithin Kamath", "Founder & CEO",
                        "Bengaluru Institute of Technology alumnus; active trader turned fintech entrepreneur.",
                        "Managed trading desks for a decade before bootstrapping Zerodha in 2010.",
                        "https://www.linkedin.com/in/nithin-kamath-81136242/", "https://zerodha.com/about/",
                        List.of("FinTech", "Capital Markets", "Go", "Python", "Product Strategy"))));

        seed("CRED", "https://cred.club", "FinTech",
                "Members-only credit card bill payment, personal finance, and lifestyle rewards platform in India.",
                "Bengaluru", 2018, "501-1000", "Growth / Late Stage",
                "https://careers.cred.club/", "https://www.linkedin.com/company/credapp/", "https://cred.club/about",
                verifiedDate, List.of("Java", "Spring Boot", "Go", "React", "Kafka", "AWS"),
                List.of(new FSeed("Kunal Shah", "Founder",
                        "Wilson College Mumbai alumnus; serial fintech and consumer internet entrepreneur.",
                        "Previously co-founded FreeCharge (acquired by Snapdeal) before founding CRED.",
                        "https://www.linkedin.com/in/kunalshah1/", "https://cred.club/about",
                        List.of("FinTech", "Consumer Product", "Design", "Java"))));

        seed("Groww", "https://groww.in", "FinTech",
                "Digital investment platform simplifying mutual funds, stocks, ETFs, and IPO investing for retail investors in India.",
                "Bengaluru", 2016, "1000+", "Growth / Late Stage",
                "https://groww.in/careers", "https://www.linkedin.com/company/groww-in/", "https://groww.in/about-us",
                verifiedDate, List.of("Java", "Spring Boot", "React", "TypeScript", "MySQL", "GCP"),
                List.of(new FSeed("Lalit Keshre", "CEO & Co-founder",
                        "IIT Bombay alumnus focused on democratizing retail investing in India.",
                        "Former VP of Product at Flipkart before co-founding Groww in 2016.",
                        "https://www.linkedin.com/in/lalitkeshre/", "https://groww.in/about-us",
                        List.of("FinTech", "Product Management", "Java", "Spring Boot", "React"))));

        seed("Zepto", "https://www.zeptonow.com", "E-commerce",
                "Quick-commerce grocery and essentials delivery platform operating dark stores across major Indian metro cities.",
                "Mumbai", 2021, "1000+", "Growth / Late Stage",
                "https://www.zeptonow.com/careers", "https://www.linkedin.com/company/zeptonow/", "https://www.zeptonow.com/about",
                verifiedDate, List.of("Java", "Go", "Python", "React", "PostgreSQL", "Kubernetes"),
                List.of(new FSeed("Aadit Palicha", "CEO & Co-founder",
                        "Co-founded Zepto to deliver groceries in minutes across Indian urban centers.",
                        "Previously co-founded KiranaKart while studying computer science at Stanford.",
                        "https://www.linkedin.com/in/aadit-palicha/", "https://www.zeptonow.com/about",
                        List.of("E-commerce", "Supply Chain", "Python", "Logistics"))));

        seed("Delhivery", "https://www.delhivery.com", "Logistics",
                "Integrated supply chain and logistics company providing express parcel, freight, and warehousing across India.",
                "Delhi NCR", 2011, "1000+", "Public (NSE: DELHIVERY)",
                "https://www.delhivery.com/careers/", "https://www.linkedin.com/company/delhivery/", "https://www.delhivery.com/about-us/",
                verifiedDate, List.of("Python", "Go", "Java", "React", "AWS", "Machine Learning"),
                List.of(new FSeed("Sahil Barua", "MD & CEO, Co-founder",
                        "NIT Surathkal and IIM Bangalore alumnus building logistics infrastructure.",
                        "Former consultant at Bain & Company before co-founding Delhivery in 2011.",
                        "https://www.linkedin.com/in/sahil-barua-45972a1/", "https://www.delhivery.com/about-us/",
                        List.of("Logistics", "Supply Chain", "Python", "Machine Learning", "AWS"))));

        seed("Shiprocket", "https://www.shiprocket.in", "Logistics",
                "E-commerce shipping and merchant enablement platform integrating courier partners, fulfillment, and checkout.",
                "Delhi NCR", 2017, "501-1000", "Growth / Late Stage",
                "https://www.shiprocket.in/careers/", "https://www.linkedin.com/company/shiprocket/", "https://www.shiprocket.in/about-us/",
                verifiedDate, List.of("PHP", "Python", "Node.js", "React", "MySQL", "AWS"),
                List.of(new FSeed("Saahil Goel", "MD & CEO, Co-founder",
                        "Delhi University and University of Pittsburgh alumnus in e-commerce logistics.",
                        "Previously worked in software and supply chain consulting before Shiprocket.",
                        "https://www.linkedin.com/in/saahilgoel/", "https://www.shiprocket.in/about-us/",
                        List.of("Logistics", "E-commerce", "Node.js", "MySQL", "Product Management"))));

        seed("Porter", "https://porter.in", "Logistics",
                "On-demand intra-city logistics and enterprise freight marketplace connecting businesses and consumers with mini-trucks.",
                "Bengaluru", 2014, "1000+", "Growth / Late Stage",
                "https://porter.in/careers", "https://www.linkedin.com/company/porter-in/", "https://porter.in/about-us",
                verifiedDate, List.of("Java", "Go", "Python", "React", "PostgreSQL"),
                List.of(new FSeed("Pranav Goel", "CEO & Co-founder",
                        "IIT Kharagpur alumnus modernizing intra-city logistics in India.",
                        "Worked at J.P. Morgan before co-founding Porter in 2014.",
                        "https://www.linkedin.com/in/pranavgoelporter/", "https://porter.in/about-us",
                        List.of("Logistics", "Marketplace", "Java", "PostgreSQL"))));

        seed("Meesho", "https://www.meesho.com", "E-commerce",
                "Value-focused Indian e-commerce marketplace empowering small sellers, entrepreneurs, and price-conscious shoppers.",
                "Bengaluru", 2015, "1000+", "Growth / Late Stage",
                "https://www.meesho.io/jobs", "https://www.linkedin.com/company/meesho/", "https://www.meesho.io/about",
                verifiedDate, List.of("Java", "Spring Boot", "Python", "React", "Kafka", "Spark"),
                List.of(new FSeed("Vidit Aatrey", "CEO & Co-founder",
                        "IIT Delhi alumnus building value e-commerce for Bharat.",
                        "Previously worked at ITC and InMobi before co-founding Meesho (YC S16).",
                        "https://www.linkedin.com/in/viditaatrey/", "https://www.meesho.io/about",
                        List.of("E-commerce", "Marketplace", "Java", "Spring Boot", "Machine Learning"))));

        seed("Nykaa", "https://www.nykaa.com", "E-commerce",
                "Omnichannel beauty, wellness, and fashion retail platform operating online marketplaces and physical stores across India.",
                "Mumbai", 2012, "1000+", "Public (NSE: NYKAA)",
                "https://www.nykaa.com/careers", "https://www.linkedin.com/company/nykaa-com/", "https://www.nykaa.com/about-us",
                verifiedDate, List.of("Java", "Node.js", "React", "MySQL", "AWS"),
                List.of(new FSeed("Falguni Nayar", "Founder & CEO",
                        "IIM Ahmedabad alumna who built India's omnichannel beauty platform.",
                        "Former Managing Director at Kotak Mahindra Capital before founding Nykaa in 2012.",
                        "https://www.linkedin.com/in/falguni-nayar-61775a69/", "https://www.nykaa.com/about-us",
                        List.of("E-commerce", "Retail", "Strategy", "Operations"))));

        seed("Sarvam AI", "https://www.sarvam.ai", "AI",
                "Full-stack generative AI company building sovereign Indian language models, voice AI agents, and enterprise AI infrastructure.",
                "Bengaluru", 2023, "51-200", "Early / Venture-Backed",
                "https://www.sarvam.ai/careers", "https://www.linkedin.com/company/sarvam-ai/", "https://www.sarvam.ai/",
                verifiedDate, List.of("Python", "PyTorch", "LLM", "Kubernetes", "NLP", "FastAPI"),
                List.of(
                        new FSeed("Vivek Raghavan", "Co-founder",
                                "PhD in Electrical & Computer Engineering from Carnegie Mellon University.",
                                "Former Chief Product Manager & Biometric Architect at UIDAI (Aadhaar) and AI4Bharat.",
                                "https://www.linkedin.com/in/vivek-raghavan-9a59b0/", "https://www.sarvam.ai/",
                                List.of("AI", "LLM", "NLP", "Python", "PyTorch")),
                        new FSeed("Pratyush Kumar", "Co-founder",
                                "IIT Bombay and ETH Zurich PhD alumnus; co-creator of AI4Bharat.",
                                "Former faculty at IIT Madras and IIT Bombay, researcher at IBM Research and Microsoft Research.",
                                "https://www.linkedin.com/in/pratyush-kumar-8828413a/", "https://www.sarvam.ai/",
                                List.of("AI", "Deep Learning", "NLP", "Python", "PyTorch"))
                ));

        seed("Yellow.ai", "https://yellow.ai", "AI",
                "Enterprise conversational AI platform automating customer support and employee experiences across voice and text channels.",
                "Bengaluru", 2016, "501-1000", "Growth / Late Stage",
                "https://yellow.ai/careers/", "https://www.linkedin.com/company/yellow-ai/", "https://yellow.ai/company/",
                verifiedDate, List.of("Node.js", "Python", "NLP", "LLM", "React", "Kubernetes"),
                List.of(new FSeed("Raghu Ravinutala", "CEO & Co-founder",
                        "NIT Warangal alumnus building enterprise conversational AI.",
                        "Previously worked in engineering leadership at Broadcom and Cisco before Yellow.ai.",
                        "https://www.linkedin.com/in/raghuravinutala/", "https://yellow.ai/company/",
                        List.of("AI", "NLP", "Node.js", "Python", "Kubernetes"))));

        seed("Uniphore", "https://www.uniphore.com", "AI",
                "Enterprise AI platform combining conversational AI, computer vision, and knowledge automation for customer workflows.",
                "Chennai", 2008, "501-1000", "Growth / Late Stage",
                "https://www.uniphore.com/careers/", "https://www.linkedin.com/company/uniphore/", "https://www.uniphore.com/company/",
                verifiedDate, List.of("Python", "Java", "NLP", "Machine Learning", "AWS"),
                List.of(new FSeed("Umesh Sachdev", "Co-founder & CEO",
                        "Jaypee Institute of Information Technology alumnus in speech and AI systems.",
                        "Incubated Uniphore at IIT Madras Research Park in 2008.",
                        "https://www.linkedin.com/in/umeshsachdev/", "https://www.uniphore.com/company/",
                        List.of("AI", "NLP", "Speech Recognition", "Python", "Enterprise Software"))));

        seed("Druva", "https://www.druva.com", "Cybersecurity",
                "Cloud-native data security, backup, and cyber resilience platform protecting enterprise SaaS and cloud workloads.",
                "Pune", 2008, "1000+", "Growth / Late Stage",
                "https://www.druva.com/company/careers/", "https://www.linkedin.com/company/druva/", "https://www.druva.com/company/",
                verifiedDate, List.of("Go", "Python", "C++", "React", "AWS", "Microservices"),
                List.of(new FSeed("Jaspreet Singh", "Founder & CEO",
                        "IIT Guwahati computer science alumnus in cloud data protection.",
                        "Worked at Veritas Technologies and Ensim before founding Druva in Pune in 2008.",
                        "https://www.linkedin.com/in/jaspreetsingh-druva/", "https://www.druva.com/company/",
                        List.of("Cybersecurity", "Cloud Infrastructure", "Go", "C++", "AWS"))));

        seed("Icertis", "https://www.icertis.com", "Enterprise Software",
                "AI-powered contract intelligence platform helping global enterprises manage commercial agreements and compliance.",
                "Pune", 2009, "1000+", "Growth / Late Stage",
                "https://www.icertis.com/company/careers/", "https://www.linkedin.com/company/icertis/", "https://www.icertis.com/company/",
                verifiedDate, List.of("C#", "Java", "React", "Azure", "NLP"),
                List.of(new FSeed("Samir Bodas", "Co-founder & CEO",
                        "NIT Warangal and UT Austin alumnus building enterprise SaaS.",
                        "Previously held leadership roles at Microsoft and founded Disha Technologies.",
                        "https://www.linkedin.com/in/samirbodas/", "https://www.icertis.com/company/",
                        List.of("Enterprise Software", "SaaS", "C#", "Azure", "NLP"))));

        seed("PubMatic", "https://pubmatic.com", "SaaS",
                "Cloud infrastructure platform enabling real-time programmatic digital advertising for publishers and media buyers.",
                "Pune", 2006, "1000+", "Public (NASDAQ: PUBM)",
                "https://pubmatic.com/careers/", "https://www.linkedin.com/company/pubmatic/", "https://pubmatic.com/about-us/",
                verifiedDate, List.of("C++", "Java", "Go", "React", "Kafka", "Big Data"),
                List.of(new FSeed("Rajeev Goel", "Co-founder & CEO",
                        "Johns Hopkins and UPenn alumnus leading global ad-tech infrastructure.",
                        "Previously co-founded Chipshot.com and worked in strategy at SAP.",
                        "https://www.linkedin.com/in/rajeevgoel/", "https://pubmatic.com/about-us/",
                        List.of("SaaS", "C++", "Java", "Distributed Systems"))));

        seed("Darwinbox", "https://darwinbox.com", "Enterprise Software",
                "Mobile-first cloud human capital management (HCM) platform serving enterprises across India, APAC, and global markets.",
                "Hyderabad", 2015, "1000+", "Growth / Late Stage",
                "https://darwinbox.com/careers", "https://www.linkedin.com/company/darwinbox/", "https://darwinbox.com/about-us",
                verifiedDate, List.of("Node.js", "Python", "Angular", "MongoDB", "AWS"),
                List.of(new FSeed("Chaitanya Peddi", "Co-founder",
                        "IIIT Hyderabad and XLRI Jamshedpur alumnus.",
                        "Worked in technology and HR consulting at EY before co-founding Darwinbox in 2015.",
                        "https://www.linkedin.com/in/chaitanyapeddi/", "https://darwinbox.com/about-us",
                        List.of("Enterprise Software", "SaaS", "Product Management", "Node.js", "AWS"))));

        seed("Keka HR", "https://www.keka.com", "SaaS",
                "Modern HR, payroll, attendance, and performance management software designed for growing Indian and global companies.",
                "Hyderabad", 2015, "501-1000", "Growth / Venture-Backed",
                "https://www.keka.com/careers", "https://www.linkedin.com/company/keka-hr/", "https://www.keka.com/about-us",
                verifiedDate, List.of("C#", ".NET", "Angular", "SQL", "Azure"),
                List.of(new FSeed("Vijay Yalamanchili", "Founder & CEO",
                        "Computer science engineer and serial SaaS founder in Hyderabad.",
                        "Previously founded Technovert before launching Keka HR in 2015.",
                        "https://www.linkedin.com/in/vijayyalamanchili/", "https://www.keka.com/about-us",
                        List.of("SaaS", "C#", ".NET", "SQL", "Product Strategy"))));

        seed("PhysicsWallah", "https://www.pw.live", "EdTech",
                "Affordable Indian edtech platform offering test preparation, engineering/medical coaching, and upskilling programs.",
                "Delhi NCR", 2020, "1000+", "Growth / Late Stage",
                "https://www.pw.live/careers", "https://www.linkedin.com/company/physicswallah/", "https://www.pw.live/about-us",
                verifiedDate, List.of("Java", "Node.js", "React", "MongoDB", "AWS"),
                List.of(new FSeed("Alakh Pandey", "Founder & CEO",
                        "Educator and entrepreneur scaling affordable online education across India.",
                        "Started PhysicsWallah YouTube channel in 2016 before expanding into a full edtech platform.",
                        "https://www.linkedin.com/in/alakh-pandey-physicswallah/", "https://www.pw.live/about-us",
                        List.of("EdTech", "Content", "Product Strategy", "React"))));

        seed("upGrad", "https://www.upgrad.com", "EdTech",
                "Online higher education and workforce skilling platform partnering with universities for degrees and tech programs.",
                "Mumbai", 2015, "1000+", "Growth / Late Stage",
                "https://www.upgrad.com/us/careers/", "https://www.linkedin.com/company/ueducation/", "https://www.upgrad.com/about/",
                verifiedDate, List.of("Java", "Python", "React", "Node.js", "AWS"),
                List.of(new FSeed("Mayank Kumar", "Co-founder",
                        "IIT Delhi and ISB Hyderabad alumnus in higher education and skilling.",
                        "Previously worked at Parthenon-EY advising global education institutions.",
                        "https://www.linkedin.com/in/mayankkumar12/", "https://www.upgrad.com/about/",
                        List.of("EdTech", "Strategy", "Python", "Product Management"))));

        seed("Scaler", "https://www.scaler.com", "EdTech",
                "Tech upskilling academy providing structured software engineering, data science, and AI mentorship programs.",
                "Bengaluru", 2019, "501-1000", "Growth / Venture-Backed",
                "https://www.scaler.com/careers/", "https://www.linkedin.com/company/scalerofficial/", "https://www.scaler.com/about/",
                verifiedDate, List.of("Ruby", "Python", "React", "PostgreSQL", "System Design"),
                List.of(new FSeed("Abhimanyu Saxena", "Co-founder",
                        "IIIT Hyderabad alumnus focused on software engineering education.",
                        "Previously worked at Fab.com and co-founded InterviewBit before Scaler.",
                        "https://www.linkedin.com/in/abhimanyusaxena/", "https://www.scaler.com/about/",
                        List.of("EdTech", "System Design", "Data Structures", "Python", "React"))));

        seed("PharmEasy", "https://pharmeasy.in", "HealthTech",
                "Online pharmacy, diagnostics, and teleconsultation platform serving patients and pharmacies across India.",
                "Mumbai", 2015, "1000+", "Growth / Late Stage",
                "https://pharmeasy.in/careers", "https://www.linkedin.com/company/pharmeasy/", "https://pharmeasy.in/about-us",
                verifiedDate, List.of("Java", "Node.js", "React", "PostgreSQL", "AWS"),
                List.of(new FSeed("Siddharth Shah", "Co-founder",
                        "SVNIT Surat and IIM Ahmedabad alumnus in digital healthcare.",
                        "Co-founded Dial Health and Ascent Health before launching PharmEasy in 2015.",
                        "https://www.linkedin.com/in/siddharth-shah-pharmeasy/", "https://pharmeasy.in/about-us",
                        List.of("HealthTech", "Supply Chain", "Java", "Node.js"))));

        seed("Tata 1mg", "https://www.1mg.com", "HealthTech",
                "Digital healthcare platform providing medicine delivery, lab diagnostics, and doctor consultations across India.",
                "Delhi NCR", 2015, "1000+", "Corporate-Backed / Growth",
                "https://www.1mg.com/jobs", "https://www.linkedin.com/company/1mg/", "https://www.1mg.com/aboutUs",
                verifiedDate, List.of("Python", "Java", "React", "PostgreSQL", "Machine Learning"),
                List.of(new FSeed("Prashant Tandon", "CEO & Co-founder",
                        "IIT Delhi and Stanford GSB alumnus transforming Indian digital healthcare.",
                        "Previously worked at McKinsey & Company and co-founded HealthKart before 1mg.",
                        "https://www.linkedin.com/in/prashanttandon/", "https://www.1mg.com/aboutUs",
                        List.of("HealthTech", "Machine Learning", "Python", "Product Management"))));

        seed("Pristyn Care", "https://www.pristyncare.com", "HealthTech",
                "Healthcare company specializing in minimally invasive elective surgeries and end-to-end patient care coordination.",
                "Delhi NCR", 2018, "1000+", "Growth / Late Stage",
                "https://www.pristyncare.com/careers/", "https://www.linkedin.com/company/pristyncare/", "https://www.pristyncare.com/about-us/",
                verifiedDate, List.of("Node.js", "Python", "React", "MongoDB", "AWS"),
                List.of(new FSeed("Harsimarbir Singh", "Co-founder",
                        "Entrepreneur building standardized surgical care infrastructure.",
                        "Previously worked at UrbanClap (Urban Company) before co-founding Pristyn Care.",
                        "https://www.linkedin.com/in/harsimarbir-singh/", "https://www.pristyncare.com/about-us/",
                        List.of("HealthTech", "Operations", "Node.js", "React"))));

        seed("Hasura", "https://hasura.io", "Developer Tools",
                "Data access infrastructure platform generating instant GraphQL and REST APIs over databases and federated services.",
                "Bengaluru", 2017, "201-500", "Growth / Late Stage",
                "https://hasura.io/careers/", "https://www.linkedin.com/company/hasura/", "https://hasura.io/about/",
                verifiedDate, List.of("Haskell", "Go", "TypeScript", "React", "GraphQL", "PostgreSQL"),
                List.of(new FSeed("Tanmai Gopal", "CEO & Co-founder",
                        "IIT Madras computer science alumnus building developer data APIs.",
                        "Co-founded 34Cross and built Hasura in Bengaluru and San Francisco.",
                        "https://www.linkedin.com/in/tanmaigopal/", "https://hasura.io/about/",
                        List.of("Developer Tools", "GraphQL", "PostgreSQL", "Go", "TypeScript"))));

        seed("Chargebee", "https://www.chargebee.com", "SaaS",
                "Subscription billing, revenue recognition, and recurring revenue management platform for SaaS and digital businesses.",
                "Chennai", 2011, "1000+", "Growth / Late Stage",
                "https://www.chargebee.com/company/careers/", "https://www.linkedin.com/company/chargebee/", "https://www.chargebee.com/company/",
                verifiedDate, List.of("Java", "Spring Boot", "React", "MySQL", "AWS"),
                List.of(new FSeed("Krish Subramanian", "Co-founder & CEO",
                        "Co-founded Chargebee in Chennai to power global SaaS subscription billing.",
                        "Previously worked at Zoho and Cognizant before co-founding Chargebee in 2011.",
                        "https://www.linkedin.com/in/krishsubramanian/", "https://www.chargebee.com/company/",
                        List.of("SaaS", "FinTech", "Java", "Spring Boot", "AWS"))));

        seed("Safe Security", "https://safe.security", "Cybersecurity",
                "Cyber risk quantification and third-party cyber risk management platform powered by AI risk models.",
                "Delhi NCR", 2012, "201-500", "Growth / Venture-Backed",
                "https://safe.security/careers/", "https://www.linkedin.com/company/safesecurity/", "https://safe.security/company/",
                verifiedDate, List.of("Python", "Java", "React", "AWS", "Machine Learning"),
                List.of(new FSeed("Saket Modi", "Co-founder & CEO",
                        "LNM Institute of Information Technology alumnus in cybersecurity.",
                        "Co-founded Lucideus (now Safe Security) in 2012, incubated in Delhi.",
                        "https://www.linkedin.com/in/saketmodi/", "https://safe.security/company/",
                        List.of("Cybersecurity", "Risk Quantification", "Python", "Machine Learning"))));

        seed("CloudSEK", "https://www.cloudsek.com", "Cybersecurity",
                "Contextual AI digital risk protection platform monitoring leaked credentials, cyber threats, and attack surfaces.",
                "Bengaluru", 2015, "201-500", "Early / Venture-Backed",
                "https://www.cloudsek.com/careers", "https://www.linkedin.com/company/cloudsek/", "https://www.cloudsek.com/about-us",
                verifiedDate, List.of("Python", "Go", "React", "Machine Learning", "Cybersecurity"),
                List.of(new FSeed("Rahul Sasi", "Founder & CEO",
                        "Cybersecurity researcher specializing in threat intelligence and vulnerability analysis.",
                        "Previously worked at Citrix and iSIGHT Partners before founding CloudSEK in 2015.",
                        "https://www.linkedin.com/in/fb1h2s/", "https://www.cloudsek.com/about-us",
                        List.of("Cybersecurity", "Threat Intelligence", "Python", "Go", "Machine Learning"))));

        log.info("Startup seed complete: {} startups, {} founders.", startupRepository.count(), founderRepository.count());
    }

    private void seed(String name, String website, String industry, String description, String location,
                      int foundedYear, String size, String fundingStage, String careers, String linkedin,
                      String sourceUrl, LocalDate verifiedDate, List<String> techs, List<FSeed> founders) {
        Startup s = new Startup();
        s.setName(name);
        s.setWebsite(website);
        s.setIndustry(industry);
        s.setDescription(description);
        s.setLocation(location);
        s.setFoundedYear(foundedYear);
        s.setEmployeeSize(size);
        s.setFundingStage(fundingStage);
        s.setCareersPage(careers);
        s.setLinkedinUrl(linkedin);
        s.setSourceUrl(sourceUrl);
        s.setLastVerifiedDate(verifiedDate);
        for (String t : techs) {
            s.getTechnologies().add(new StartupTechnology(s, t));
        }
        for (FSeed fs : founders) {
            Founder f = new Founder();
            f.setStartup(s);
            f.setFounderName(fs.name);
            f.setDesignation(fs.designation);
            f.setBackground(fs.background);
            f.setProfessionalExperience(fs.experience);
            f.setLinkedinUrl(fs.linkedin);
            f.setPublicEmail(null);
            f.setEmailSource("Not publicly listed");
            f.setVerificationStatus(VerificationStatus.UNAVAILABLE);
            f.setVerificationDate(verifiedDate);
            f.setSourceUrl(fs.sourceUrl);
            for (String sk : fs.skills) {
                f.getSkills().add(new FounderSkill(f, sk));
            }
            s.getFounders().add(f);
        }
        startupRepository.save(s);
    }

    private record FSeed(String name, String designation, String background, String experience,
                         String linkedin, String sourceUrl, List<String> skills) {}
}
