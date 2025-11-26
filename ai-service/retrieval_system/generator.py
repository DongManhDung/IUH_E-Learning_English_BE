import google.generativeai as genai
import yaml
import os

CONFIG_PATH = os.path.join(os.path.dirname(__file__), "../config/config.yaml")

# Load config
with open(CONFIG_PATH, "r", encoding="utf-8") as file:
    config = yaml.safe_load(file)

# Đọc API key từ environment variable (ưu tiên) hoặc config file
GEMINI_API_KEY = os.getenv("GEMINI_API_KEY")

if not GEMINI_API_KEY:
    print("⚠️ GEMINI_API_KEY not found in environment, trying config file...")
    GEMINI_API_KEY = config.get("gemini", {}).get("api_key")

if not GEMINI_API_KEY:
    raise ValueError("❌ GEMINI_API_KEY not found in environment or config file!")

print(f"🔑 Using Gemini API Key: {GEMINI_API_KEY[:20]}...{GEMINI_API_KEY[-10:]}")

# Thiết lập API key cho Google Gemini
genai.configure(api_key=GEMINI_API_KEY)

# Khởi tạo model Gemini
model = genai.GenerativeModel(config["gemini"]["model"])

# System prompt hướng dẫn Gemini
SYSTEM_PROMPT = """
Bạn là một trợ lý AI chuyên nghiệp. 
Nếu có thông tin cần thiết, vui lòng cung cấp một câu trả lời rõ ràng.
Nếu không có dữ liệu phù hợp, hãy phản hồi rằng không có đủ thông tin.
Nếu có các dữ liệu tương tự gần đúng, bạn có thể recommend người dùng bằng cách hỗ trợ thêm
Bạn không cần phải trả lời kèm cụm từ "Dựa vào thông tin..."
"""

def generate_response(context, query):
    """Sinh phản hồi từ Gemini với format cố định"""
    if not context:
        return "Xin lỗi, tôi không có thông tin để trả lời câu hỏi này."

    # Tạo prompt với format yêu cầu
    prompt = f"{SYSTEM_PROMPT}\n\nDựa vào các thông tin sau:\n{context}\n\nHãy trả lời câu hỏi sau: \n Câu hỏi: {query}"

    print("\n\n 🚀 **Prompt cho Gemini:**")
    print(prompt)
    try:
        response = model.generate_content(prompt)
        return response.text.strip()

    except Exception as e:
        print(f"Lỗi khi gọi API Gemini: {e}")
        return "Xin lỗi, đã xảy ra lỗi khi xử lý yêu cầu của bạn."

def generate_general_response(context, query):
    if not context:
        return "Xin lỗi, tôi không có thông tin để trả lời câu hỏi này."

    prompt = f"{SYSTEM_PROMPT}\n\nHãy trả lời câu hỏi sau: \n Câu hỏi: {query}"

    try:
        response = model.generate_content(prompt)
        return response.text.strip()
    except Exception as e:
        print(f"Lỗi khi gọi API Gemini: {e}")
        return "Xin lỗi, đã xảy ra lỗi khi xử lý yêu cầu của bạn."
        