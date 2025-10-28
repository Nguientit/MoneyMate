require('dotenv').config();
const express = require('express');
const router = express.Router();
const { GoogleGenerativeAI } = require('@google/generative-ai');

const GEMINI_API_KEY = process.env.GEMINI_API_KEY;
if (!GEMINI_API_KEY) {
    return res.status(500).json({ success: false, message: "Backend chưa cấu hình Gemini API Key." });
}

const genAI = new GoogleGenerativeAI(GEMINI_API_KEY);

// Định nghĩa Schema (cấu trúc) mà chúng ta muốn Gemini trả về
// Dựa trên đặc tả của bạn (model/Transaction.java)
const responseSchema = {
    type: "ARRAY",
    items: {
        type: "OBJECT",
        properties: {
            "type": { "type": "STRING", "enum": ["expense", "income"] },
            "category": { "type": "STRING" },
            "description": { "type": "STRING" },
            "amount": { "type": "NUMBER" }
        },
        required: ["type", "category", "description", "amount"]
    }
};

// API Endpoint: POST /api/ai/process-text
router.post('/process-text', async (req, res) => {
    if (!GEMINI_API_KEY || GEMINI_API_KEY === "AIzaSyBUbLAjVcjBQk2zbwJ8kaE6QezKLhzJNk4") {
         return res.status(500).json({ success: false, message: "Backend chưa cấu hình Gemini API Key." });
    }

    try {
        const { text } = req.body; // Nhận text từ app
        if (!text) {
            return res.status(400).json({ success: false, message: 'No text provided' });
        }

        // 1. Cấu hình model để sử dụng JSON mode
        const model = genAI.getGenerativeModel({
            model: "gemini-2.5-flash",
            generationConfig: {
                responseMimeType: "application/json",
                responseSchema: responseSchema, // Ép buộc output phải theo schema này
            },
        });

        // 2. Tạo Prompt (Dựa trên đặc tả của bạn)
        // (Chúng ta không cần nói về JSON nữa, vì đã có responseSchema)
        const prompt = `
            Bạn là chuyên gia tài chính. Phân tích văn bản sau thành các giao dịch.
            Quy tắc:
            - Số tiền chi tiêu phải là SỐ ÂM.
            - Số tiền thu nhập phải là SỐ DƯƠNG.
            - 'Lương', 'Thưởng' -> type: 'income', category: 'Tiền lương' (hoặc 'Tiền thưởng').
            - 'Ăn', 'Uống', 'Nhà hàng', 'Cà phê', 'Phở', 'Cơm' -> type: 'expense', category: 'Ăn uống'.
            - 'Mua', 'Quần', 'Áo', 'Shopee' -> type: 'expense', category: 'Mua sắm'.
            - 'Xăng', 'Grab', 'Bus' -> type: 'expense', category: 'Di chuyển'.
            - Nếu không rõ -> type: 'expense', category: 'Khác'.

            Văn bản của người dùng: "${text}"
        `;

        console.log("Calling Gemini with prompt:", prompt); // Log prompt
        // 3. Gọi Gemini API
        const result = await model.generateContent({
            prompt: prompt
        });

        // Lấy JSON trực tiếp
        let parsedJson;
        try {
            parsedJson = result.output[0].content[0].text ? JSON.parse(result.output[0].content[0].text) : null;
        } catch(e) {
            console.error("Failed to parse JSON from Gemini:", e, "Raw result:", result);
            throw e;
        }

        if (!parsedJson) {
            throw new Error("Gemini returned empty or invalid JSON");
        }

        res.status(200).json(parsedJson);

    } catch (error) {
        console.error('Error processing AI request:', error); // In toàn bộ đối tượng lỗi
                // Trả về thông báo lỗi cụ thể hơn nếu có thể
                let errorMessage = 'Failed to process AI request';
                if (error.message) {
                     errorMessage += `: ${error.message}`;
                }
        res.status(500).json({ success: false, message: 'Failed to process AI request' });
    }
});

module.exports = router;
