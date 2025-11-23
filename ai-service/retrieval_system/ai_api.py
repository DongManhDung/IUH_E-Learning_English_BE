# FastAPI Application for Chatbot and Writing Evaluation
# ====================================================

# Standard Library Imports
import os
import json
import yaml
import requests

# Third-party Imports
from fastapi import FastAPI, HTTPException, Body
# from fastapi.middleware.cors import CORSMiddleware  # Removed - handled by API Gateway
from pydantic import BaseModel
import google.generativeai as genai
from openai import OpenAI
import re
# ====================================================
# UTILITY FUNCTION TO EXTRACT JSON FROM AI OUTPUT
# ====================================================
def extract_json(text):
    """
    Loại bỏ markdown code block nếu có, chỉ lấy object JSON đầu tiên trong chuỗi.
    """
    match = re.search(r"\{[\s\S]*\}", text)
    if match:
        return match.group(0)
    return text

# Local Imports
from retrieval_system.retrieval import search_answer
from retrieval_system.generator import generate_response

# ====================================================
# APPLICATION SETUP
# ====================================================

app = FastAPI(
    title="Chatbot & Writing Evaluation API",
    description="API for chatbot queries and English writing evaluation",
    version="1.0.0"
)

# CORS Middleware Configuration - REMOVED
# API Gateway handles CORS at port 8080
# All requests should go through API Gateway:
# - http://localhost:8080/ai-service/writing-eval
# - http://localhost:8080/ai-service/query
# - http://localhost:8080/ai-service/custom-eval
# app.add_middleware(
#     CORSMiddleware,
#     allow_origins=["*"],
#     allow_credentials=True,
#     allow_methods=["*"],
#     allow_headers=["*"],
# )

# ====================================================
# PYDANTIC MODELS
# ====================================================

class ChatRequest(BaseModel):
    """Model for chatbot query requests"""
    query: str

class WritingEvalRequest(BaseModel):
    """Model for writing evaluation requests"""
    title: str
    requirement: str
    level: str
    urlImage: str = None  # Optional field
    userContent: str

class CustomEvalRequest(BaseModel):
    """Model for custom prompt evaluation requests"""
    prompt: str          # Custom prompt from user
    content: str         # Question or content to be processed by AI
    provider: str = "gemini"  # AI provider selection, default is gemini
    api_key: str = None  # Optional custom API key
    model: str = None    # Optional custom model

# ====================================================
# MAIN ENDPOINTS
# ====================================================

@app.get("/")
def root():
    """Root endpoint - API health check"""
    return {"message": "Chat API đang chạy!"}

# ====================================================
# CHATBOT ENDPOINTS
# ====================================================

@app.post("/query")
def chat(request: ChatRequest):
    """
    Chatbot API endpoint
    Receives questions and returns answers from chatbot
    """
    try:
        # Search for data in Qdrant
        context = search_answer(request.query)
        
        # Generate response from model
        response = generate_response(context, request.query)
                
        return {
            "query": request.query, 
            "response": response
        }
    except Exception as e:
        raise HTTPException(
            status_code=500, 
            detail=f"Lỗi xử lý: {str(e)}"
        )

# ====================================================
# WRITING EVALUATION ENDPOINTS
# ====================================================

@app.post("/writing-eval")
def writing_eval(request: WritingEvalRequest):
    """
    English Writing Evaluation API
    Receives writing information and returns AI evaluation
    """
    try:
        # Load configuration and prompt
        config = load_config()
        prompt_template = load_prompt()

        # Create complete prompt from template and user data
        try:
            prompt = prompt_template.format(
                title=request.title,
                requirement=request.requirement,
                level=request.level,
                urlImage=request.urlImage or "",
                userContent=request.userContent
            )
        except Exception:
            # If template has no placeholders, just concatenate information
            prompt = (
                f"{prompt_template}\n\n"
                f"Tiêu đề: {request.title}\n"
                f"Yêu cầu: {request.requirement}\n"
                f"Trình độ: {request.level}\n"
                f"Nội dung: {request.userContent}"
            )

        # Get provider configuration
        provider = config.get('provider', 'gemini')
        if provider == 'gemini':
            api_key = config['gemini']['api_key']
            model = config['gemini']['model']
        else:
            api_key = config['openai']['api_key']
            model = config['openai']['model']

        # Call AI for evaluation
        raw_result_w = call_ai_eval(api_key, model, prompt, provider)
        result = extract_json(raw_result_w)
        
        try:
            result_obj = json.loads(result)
        except Exception:
            result_obj = result
        print("in ra result:", result_obj)
        return {
            "title": request.title,
            "level": request.level,
            "requirement": request.requirement,
            "userContent": request.userContent,
            "evalResult": result_obj
        }
    except Exception as e:
        raise HTTPException(
            status_code=500, 
            detail=f"Lỗi xử lý: {str(e)}"
        )

# ====================================================
# CUSTOM EVALUATION ENDPOINTS
# ====================================================

@app.post("/custom-eval")
def custom_eval(request: CustomEvalRequest):
    """
    Custom Prompt Evaluation API
    Allows sending custom prompts and content for AI processing
    
    Args:
        prompt: AI instruction prompt (can be template or specific requirement)
        content: Actual content for AI to process (questions, articles, etc.)
        provider: AI provider selection ("gemini" or "openai"), default is gemini
        api_key, model: Can be passed directly or taken from config if not provided
    
    Returns:
        AI response according to the sent prompt
    """
    try:
        # If api_key or model not provided, get from config
        config = load_config()
        provider = request.provider or config.get('provider', 'gemini')
        api_key = request.api_key or (
            config[provider]['api_key'] if provider in config else None
        )
        model = request.model or (
            config[provider]['model'] if provider in config else None
        )

        if not api_key or not model:
            raise Exception("Thiếu API key hoặc model cho provider đã chọn!")

        # Combine prompt and content to send to AI
        full_prompt = f"{request.prompt}\n\nNội dung: {request.content}"

        # Call AI for processing
        raw_result = call_ai_eval(api_key, model, full_prompt, provider)
        result = extract_json(raw_result)

        print("in ra result:", result)
        return {
            "prompt": request.prompt,
            "content": request.content,
            "result": result
        }
    except Exception as e:
        raise HTTPException(
            status_code=500, 
            detail=f"Lỗi xử lý: {str(e)}"
        )

# ====================================================
# CONFIGURATION AND FILE LOADING FUNCTIONS
# ====================================================

def load_config():
    """
    Load configuration from YAML file with multiple path searching
    
    Returns:
        dict: Configuration dictionary
    """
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
    
    # If no config file found, create default configuration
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
    """
    Load prompt template with multiple path searching
    
    Returns:
        str: Prompt template content
    """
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
    
    # If no prompt file found, use default prompt
    print("Warning: No prompt file found, using default prompt")
    return (
        "Bạn là một giáo viên tiếng Anh chuyên nghiệp. "
        "Hãy đánh giá bài viết tiếng Anh theo các tiêu chí: "
        "nội dung, cấu trúc, ngữ pháp, từ vựng, chính tả. "
        "Đưa ra điểm số và gợi ý cải thiện."
    )

# ====================================================
# AI API CALLING FUNCTIONS
# ====================================================

def call_gemini_api(api_key: str, model: str, prompt: str):
    """
    Call Gemini API using SDK
    
    Args:
        api_key: Gemini API key
        model: Model name
        prompt: Input prompt
        
    Returns:
        str: Generated response
    """
    try:
        genai.configure(api_key=api_key)
        
        # Create model instance
        gemini_model = genai.GenerativeModel(model)
        
        # Send request
        response = gemini_model.generate_content(prompt)
        
        return response.text
        
    except Exception as e:
        raise Exception(f"Lỗi Gemini API: {str(e)}")

def call_gemini_rest_api(api_key: str, model: str, prompt: str):
    """
    Call Gemini REST API (backup method)
    
    Args:
        api_key: Gemini API key
        model: Model name
        prompt: Input prompt
        
    Returns:
        str: Generated response
    """
    try:
        url = (
            f"https://generativelanguage.googleapis.com/v1beta/"
            f"models/{model}:generateContent?key={api_key}"
        )
        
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

def call_openai_api(api_key: str, model: str, prompt: str):
    """
    Call OpenAI API
    
    Args:
        api_key: OpenAI API key
        model: Model name
        prompt: Input prompt
        
    Returns:
        str: Generated response
    """
    try:
        client = OpenAI(api_key=api_key)
        
        response = client.chat.completions.create(
            model=model,
            messages=[
                {
                    "role": "system", 
                    "content": "Bạn là một giáo viên tiếng Anh chuyên nghiệp, chấm bài viết theo chuẩn quốc tế."
                },
                {
                    "role": "user", 
                    "content": prompt
                }
            ],
            max_tokens=2000,
            temperature=0.7
        )
        
        return response.choices[0].message.content
        
    except Exception as e:
        raise Exception(f"Lỗi OpenAI API: {str(e)}")

def call_ai_eval(api_key: str, model: str, prompt: str, provider: str = "gemini"):
    """
    Call AI API for evaluation
    
    Args:
        api_key: API key for the provider
        model: Model name
        prompt: Input prompt
        provider: AI provider ("gemini" or "openai")
        
    Returns:
        str: AI evaluation result
    """
    if not api_key:
        raise Exception("API key không được để trống")
    
    if provider.lower() == "gemini":
        # Try SDK first
        try:
            return call_gemini_api(api_key, model, prompt)
        except:
            # Fallback to REST API
            return call_gemini_rest_api(api_key, model, prompt)
            
    elif provider.lower() == "openai":
        return call_openai_api(api_key, model, prompt)
    else:
        raise Exception(f"Provider '{provider}' không được hỗ trợ")

# ====================================================
# APPLICATION ENTRY POINT
# ====================================================

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)