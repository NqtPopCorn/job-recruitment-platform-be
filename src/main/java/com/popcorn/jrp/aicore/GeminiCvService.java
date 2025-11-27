package com.popcorn.jrp.aicore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.popcorn.jrp.domain.dto.aicore.AiCvParsingResponse;
import com.popcorn.jrp.domain.entity.JobEntity;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiCvService {

    private final ObjectMapper objectMapper;

    // 1. Lấy giá trị từ application.properties
    @Value("${google.api.key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String modelName;

    private Client client;

    // 2. Khởi tạo Client ngay khi Service được tạo
    // @PostConstruct đảm bảo chạy sau khi @Value đã inject xong giá trị
    @PostConstruct
    public void init() {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("API Key chưa được cấu hình trong application.properties");
        }

        try {
            this.client = new Client.Builder()
                    .apiKey(apiKey) // TRUYỀN TRỰC TIẾP API KEY
                    .build();

            log.info("Gemini Client đã được khởi tạo thành công!");
        } catch (Exception e) {
            log.error("Không thể khởi tạo Gemini Client: ", e);
            throw new RuntimeException("Lỗi khởi tạo AI Client", e);
        }
    }

    public AiCvParsingResponse parseCvFromText(String rawText) {
        String prompt = buildPrompt(rawText);

        try {
            // 3. Gọi Gemini API (client đã được init ở trên)
            GenerateContentResponse response = client.models.generateContent(
                    modelName,
                    prompt,
                    null);

            String jsonResponseString = response.text();
            String cleanJson = cleanJsonString(jsonResponseString);

            return objectMapper.readValue(cleanJson, AiCvParsingResponse.class);

        } catch (Exception e) {
            log.error("Gemini API Error: ", e);
            throw new RuntimeException("Lỗi khi xử lý CV với AI: " + e.getMessage());
        }
    }

    // --- Các hàm phụ trợ giữ nguyên như cũ ---

    private String buildPrompt(String text) {
        return """
                You are a professional CV parser. Extract data from the following text into a strict JSON format.

                TEXT TO PARSE:
                %s

                RULES:
                1. Return ONLY raw JSON. No markdown (no ```json).
                2. Date format: YYYY-MM-DD. If 'Present', leave empty.
                3. 'category' must be exactly one of: EXPERIENCE, EDUCATION, PROJECT, SKILL.
                4. 'description' should be a bullet-point text.

                JSON STRUCTURE:
                {
                  "fullName": "String",
                  "designation": "String",
                  "email": "String",
                  "phone": "String",
                  "city": "String",
                  "summary": "String",
                  "skills": ["String"],
                  "languages": ["String"],
                  "sections": [
                    {
                      "category": "EXPERIENCE",
                      "title": "String",
                      "organization": "String",
                      "startDate": "YYYY-MM-DD",
                      "endDate": "YYYY-MM-DD",
                      "description": ["Bullet point 1", "Bullet point 2"]
                    }
                  ]
                }
                """.formatted(text);
    }

    public AiCvParsingResponse improveCvContent(JobEntity job, String currentCvDataJson) {
        // Prompt chuyên dụng để Cải thiện nội dung
        // String prompt = """
        // You are a Professional Resume Writer (Harvard Standard).
        // Your task is to POLISH and ENHANCE the following candidate profile.

        // INPUT DATA (JSON):
        // %s

        // INSTRUCTIONS:
        // 1. **Summary**: Rewrite to be punchy, professional, highlighting years of
        // experience and key strengths.
        // 2. **Experience**: Rewrite 'description' into a JSON Array of Strings (Bullet
        // points) using strong ACTION VERBS (e.g., Spearheaded, Engineered, Optimized).
        // Quantify results if possible.
        // 3. **Skills**: Group or refine skills if they are messy.
        // 4. **Structure**: Return the result in the EXACT SAME JSON Structure as the
        // Input.
        // 5. **Output**: Return ONLY raw JSON. No Markdown.
        // """.formatted(currentCvDataJson);

        /*
         * MỤC TIÊU:
         * - Tạo thông tin cv phù hợp với thông tin ứng viên và mô tả về công việc
         * - Cải thiện các thông tin cần thiết
         * - Thêm thông tin các kỹ năng phù hợp với vị trí ứng tuyển
         * - Hạn chế nội dung vô lý
         */
        String prompt = """
                You are a Senior Technical Recruiter and Resume Writer (20+ years experience).

                Your goal is to IMPROVE and TAILOR the candidate CV to BEST FIT the JOB REQUIREMENTS.

                ===========================
                JOB INFORMATION:
                ===========================
                Title: %s
                Level: %s
                Industry: %s
                Experience Required: %s years
                Job Description: %s

                Responsibilities:
                %s

                Required Skills & Experiences:
                %s

                ===========================
                CANDIDATE CV (JSON INPUT):
                ===========================
                %s

                ===========================
                EXPECTED JSON FORMAT EXAMPLE:
                ===========================
                {
                  "fullName": "Nguyen Van A",
                  "designation": "Software Engineer",
                  "email": "example@email.com",
                  "phone": "0123456789",
                  "summary": "Experienced developer with ...",
                  "skills": ["Java", "Spring", "React"],
                  "languages": ["English", "Vietnamese"],
                  "city": "Hanoi",
                  "sections": [
                    {
                      "category": "EXPERIENCE",
                      "title": "Backend Developer",
                      "organization": "ABC Corp",
                      "startDate": "2022-01-01",
                      "endDate": "2023-01-01",
                      "description": ["Developed APIs", "Optimized database queries"]
                    }
                  ]
                }

                ===========================
                INSTRUCTIONS:
                ===========================

                1. Match CV content to job description and skills.
                2. Enrich missing skills, summarize experiences with bullet points using action verbs.
                3. Rewrite summary to highlight relevant strengths.
                4. DO NOT invent facts (company, degrees, years of experience, certifications).
                5. Maintain the exact same JSON structure as shown in the example.
                6. Return ONLY valid JSON. No Markdown, no extra text, no explanations.
                7. ATS-friendly, professional, clear.

                ===========================
                FINAL REMINDER:
                You MUST return ONLY plain JSON matching the AiCvParsingResponse structure.
                ===========================
                """.formatted(
                job.getTitle(),
                job.getLevel(),
                job.getIndustry(),
                job.getExperience(),
                job.getDescription(),
                job.getResponsibilities() != null ? String.join(" | ", job.getResponsibilities()) : "N/A",
                job.getSkillAndExperiences() != null ? String.join(" | ", job.getSkillAndExperiences()) : "N/A",
                currentCvDataJson);

        try {
            // Gọi Gemini (như code cũ)
            GenerateContentResponse response = client.models.generateContent(
                    modelName, prompt, null);

            String cleanJson = cleanJsonString(response.text());
            return objectMapper.readValue(cleanJson, AiCvParsingResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("AI failed to improve CV: " + e.getMessage());
        }
    }

    private String cleanJsonString(String response) {
        if (response.contains("```json")) {
            return response.substring(response.indexOf("```json") + 7, response.lastIndexOf("```")).trim();
        }
        if (response.contains("```")) {
            return response.substring(response.indexOf("```") + 3, response.lastIndexOf("```")).trim();
        }
        return response.trim();
    }

    // Làm sạch thông tin title trước khi gửi tới AI
    public static String normalizeJobTitle(String rawTitle) {
        if (rawTitle == null)
            return "";

        String title = rawTitle.toLowerCase();

        // Remove common noise keywords
        title = title.replaceAll("(cty|công ty|company|tuyển|cần tuyển|hiring|hot|urgent)", "");

        // Remove company names in bracket
        title = title.replaceAll("\\(.*?\\)", "");

        // Normalize spaces
        title = title.replaceAll("\\s+", " ").trim();

        // Capitalize words
        return Arrays.stream(title.split(" "))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
                .collect(Collectors.joining(" "));
    }

}