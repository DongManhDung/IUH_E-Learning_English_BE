from fastapi import FastAPI, HTTPException, Body
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from retrieval_system.retrieval import search_answer
from retrieval_system.generator import generate_response

# --- Writing Evaluation imports ---
import yaml
import os
import requests
import json
import google.generativeai as genai
from openai import OpenAI

app = FastAPI()

# Allow CORS from all origins
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# --- Chatbot Models ---
class ChatRequest(BaseModel):
    query: str

# --- Writing Evaluation Models ---
class WritingEvalRequest(BaseModel):
    title: str
    requirement: str
    level: str
    urlImage: str = None  # Optional field
    userContent: str

# --- Writing Evaluation Endpoint ---
@app.post("/writing-eval")
def writing_eval(request: WritingEvalRequest):
    """
    API chấm bài viết tiếng Anh.
    Nhận thông tin bài viết, trả về đánh giá từ AI.
    """
    try:
        # Load config và prompt
        config = load_config()
        prompt_template = load_prompt()

        # Tạo prompt hoàn chỉnh từ template và dữ liệu người dùng
        try:
            prompt = prompt_template.format(
                title=request.title,
                requirement=request.requirement,
                level=request.level,
                urlImage=request.urlImage or "",
                userContent=request.userContent
            )
        except Exception:
            # Nếu template không có placeholder, chỉ nối thông tin
            prompt = f"{prompt_template}\n\nTiêu đề: {request.title}\nYêu cầu: {request.requirement}\nTrình độ: {request.level}\nNội dung: {request.userContent}"

        provider = config.get('provider', 'gemini')
        if provider == 'gemini':
            api_key = config['gemini']['api_key']
            model = config['gemini']['model']
        else:
            api_key = config['openai']['api_key']
            model = config['openai']['model']

        # Gọi AI để chấm bài
        result = call_ai_eval(api_key, model, prompt, provider)

        return {
            "title": request.title,
            "level": request.level,
            "requirement": request.requirement,
            "userContent": request.userContent,
            "evalResult": result
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Lỗi xử lý: {str(e)}")
# --- Chatbot Endpoints ---
@app.post("/query")
def chat(request: ChatRequest):
    """API nhận câu hỏi và trả về câu trả lời từ chatbot."""
    try:
        # Tìm kiếm dữ liệu trong Qdrant
        context = search_answer(request.query)
        
        # Sinh câu trả lời từ model
        response = generate_response(context, request.query)
                
        return {"query": request.query, "response": response}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Lỗi xử lý: {str(e)}")

@app.get("/")
def root():
    return {"message": "Chat API đang chạy!"}

# --- Writing Evaluation Functions ---
def load_config():
    """Load config từ file YAML với multiple paths để tìm"""
    possible_paths = [
        os.path.join(os.path.dirname(__file__), '../config/config.yaml'),
        os.path.join(os.path.dirname(__file__), 'config.yaml'),
        os.path.join(os.getcwd(), 'config/config.yaml'),
        os.path.join(os.getcwd(), 'config.yaml'),
        'config.yaml'
    ]
    
    for config_path in possible_paths:
        try:
            if os.path.exists(config_path):
                with open(config_path, 'r', encoding='utf-8') as f:
                    config = yaml.safe_load(f)
                    print(f"Loaded config from: {config_path}")
                    return config
        except Exception as e:
            print(f"Failed to load config from {config_path}: {e}")
            continue
    
    # Nếu không tìm thấy file config nào, tạo config mặc định
    print("Warning: No config file found, using default configuration")
    return {
        'provider': 'gemini',
        'gemini': {
            'api_key': '',
            'model': 'gemini-1.5-flash'
        },
        'openai': {
            'api_key': '',
            'model': 'gpt-3.5-turbo'
        }
    }

def load_prompt():
    """Load prompt với multiple paths để tìm"""
    possible_paths = [
        os.path.join(os.path.dirname(__file__), 'writing_eval_prompt.txt'),
        os.path.join(os.path.dirname(__file__), '../writing_eval_prompt.txt'),
        os.path.join(os.getcwd(), 'writing_eval_prompt.txt'),
        'writing_eval_prompt.txt'
    ]
    
    for prompt_path in possible_paths:
        try:
            if os.path.exists(prompt_path):
                with open(prompt_path, 'r', encoding='utf-8') as f:
                    content = f.read()
                    print(f"Loaded prompt from: {prompt_path}")
                    return content
        except Exception as e:
            print(f"Failed to load prompt from {prompt_path}: {e}")
            continue
    
    # Nếu không tìm thấy file prompt, sử dụng prompt mặc định
    print("Warning: No prompt file found, using default prompt")
    return """Bạn là một giáo viên tiếng Anh chuyên nghiệp. Hãy đánh giá bài viết tiếng Anh theo các tiêu chí: nội dung, cấu trúc, ngữ pháp, từ vựng, chính tả. Đưa ra điểm số và gợi ý cải thiện."""

def call_gemini_api(api_key: str, model: str, prompt: str):
    """Gọi Gemini API"""
    try:
        genai.configure(api_key=api_key)
        
        # Tạo model instance
        gemini_model = genai.GenerativeModel(model)
        
        # Gửi request
        response = gemini_model.generate_content(prompt)
        
        return response.text
        
    except Exception as e:
        raise Exception(f"Lỗi Gemini API: {str(e)}")

def call_openai_api(api_key: str, model: str, prompt: str):
    """Gọi OpenAI API"""
    try:
        client = OpenAI(api_key=api_key)
        
        response = client.chat.completions.create(
            model=model,
            messages=[
                {"role": "system", "content": "Bạn là một giáo viên tiếng Anh chuyên nghiệp, chấm bài viết theo chuẩn quốc tế."},
                {"role": "user", "content": prompt}
            ],
            max_tokens=2000,
            temperature=0.7
        )
        
        return response.choices[0].message.content
        
    except Exception as e:
        raise Exception(f"Lỗi OpenAI API: {str(e)}")

def call_gemini_rest_api(api_key: str, model: str, prompt: str):
    """Gọi Gemini REST API (backup method)"""
    try:
        url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={api_key}"
        
        headers = {
            'Content-Type': 'application/json',
        }
        
        data = {
            "contents": [{
                "parts": [{
                    "text": prompt
                }]
            }],
            "generationConfig": {
                "temperature": 0.7,
                "maxOutputTokens": 2000,
            }
        }
        
        response = requests.post(url, headers=headers, json=data)
        response.raise_for_status()
        
        result = response.json()
        return result['candidates'][0]['content']['parts'][0]['text']
        
    except Exception as e:
        raise Exception(f"Lỗi Gemini REST API: {str(e)}")

def call_ai_eval(api_key: str, model: str, prompt: str, provider: str = "gemini"):
    """
    Gọi AI API để chấm bài
    provider: "gemini" hoặc "openai"
    """
    if not api_key:
        raise Exception("API key không được để trống")
    
    if provider.lower() == "gemini":
        # Thử SDK trước
        try:
            return call_gemini_api(api_key, model, prompt)
        except:
            # Fallback sang REST API
            return call_gemini_rest_api(api_key, model, prompt)
            
    elif provider.lower() == "openai":
        return call_openai_api(api_key, model, prompt)
    else:
        raise Exception(f"Provider '{provider}' không được hỗ trợ")
