from qdrant_client import QdrantClient
import yaml
import os
from google import genai
from typing import List, Dict, Any, Optional, Tuple

CONFIG_PATH = os.path.join(os.path.dirname(__file__), "../config/config.yaml")

# Load config
with open(CONFIG_PATH, "r", encoding="utf-8") as file:
    config = yaml.safe_load(file)

# Kiểm tra nếu đang chạy trong Docker
RUNNING_IN_DOCKER = os.getenv("DOCKERIZED", "false").lower() == "true"

# Chọn host phù hợp
if RUNNING_IN_DOCKER:
    qdrant_host = "http://qdrant:6333"  # Dùng trong Docker
else:
    qdrant_host = config["qdrant"]["host"]  # Dùng trong Local

# Kết nối Qdrant
client = QdrantClient(qdrant_host)

# Collection names
faq_collection_name = config["qdrant"]["collection_name"]
course_collection_name = config["qdrant"]["course_collection_name"]

embedding_model_name = config["embedding_model"]["name"]

# Get Gemini API key from environment variable (priority) or fallback to config
GEMINI_API_KEY = os.getenv("GEMINI_API_KEY")
if not GEMINI_API_KEY:
    GEMINI_API_KEY = config["gemini"]["api_key"]
    if not GEMINI_API_KEY or GEMINI_API_KEY == "":
        raise ValueError("GEMINI_API_KEY not found in environment variables or config file!")

print(f"🔑 Using Gemini API Key: {GEMINI_API_KEY[:20]}...{GEMINI_API_KEY[-10:] if len(GEMINI_API_KEY) > 30 else ''}")

def get_embedding(text):
    """Tạo embedding cho text"""
    try:
        genai_client = genai.Client(api_key=GEMINI_API_KEY)
        result = genai_client.models.embed_content(
            model=embedding_model_name,
            contents=text
        )
        return list(map(float, result.embeddings[0].values))
    except Exception as e:
        print(f" Lỗi tạo embedding: {e}")
        return None

def search_in_collection(query_embedding: List[float], collection_name: str, 
                        threshold: float, max_results: int) -> List[Tuple[float, Dict[str, Any]]]:
    """Tìm kiếm trong một collection cụ thể"""
    try:
        results = client.search(
            collection_name=collection_name,
            query_vector=query_embedding,
            limit=max_results
        )
        
        relevant_results = [
            (res.score, res.payload) 
            for res in results 
            if res.score > threshold
        ]
        
        return relevant_results
    except Exception as e:
        print(f" Lỗi search trong collection {collection_name}: {e}")
        return []

def search_courses(query: str, threshold: Optional[float] = None, 
                  max_results: Optional[int] = None) -> List[Tuple[float, str]]:
    """Tìm kiếm khóa học dựa trên query"""
    threshold = threshold or config["qdrant"].get("course_threshold", 0.6)
    max_results = max_results or config["qdrant"].get("course_max_results", 10)
    
    query_embedding = get_embedding(query)
    if not query_embedding:
        return []
    
    try:
        course_results = search_in_collection(
            query_embedding, course_collection_name, threshold, max_results
        )
        
        # Format kết quả cho course
        formatted_results = []
        for score, payload in course_results:
            course_info = (
                f"Khóa học: {payload.get('course_title', '')}\n"
                f"Mô tả: {payload.get('text', '')}\n"
                f"Trình độ: {payload.get('course_level', '')}\n"
                f"Thời lượng: {payload.get('course_duration', '')}\n"
                f"Đánh giá: {payload.get('course_rating', 0)}/5 sao\n"
                f"Thumbnail: {payload.get('course_thumbnail', '')}\n"
                f"Link khóa học: {payload.get('course_url', '')}"
            )
            formatted_results.append((score, course_info))
        
        if formatted_results:
            # Debug log disabled for clean output
            # print(f"\n **Tìm thấy {len(formatted_results)} khóa học phù hợp:**")
            # for idx, (score, course_info) in enumerate(formatted_results, start=1):
            #     print(f"Khóa học {idx}:  Score: {score:.4f}")
            #     print(f"   {course_info}\n")
            pass
        
        return formatted_results
        
    except Exception as e:
        print(f" Lỗi search course: {e}")
        return []

def search_answer(query: str, threshold: Optional[float] = None, 
                 max_results: Optional[int] = None, 
                 include_courses: bool = True) -> Optional[str]:
    """
    Tìm kiếm câu trả lời từ cả FAQ và course data
    
    Args:
        query: Câu hỏi tìm kiếm
        threshold: Ngưỡng similarity cho FAQ
        max_results: Số kết quả tối đa cho FAQ
        include_courses: Có tìm kiếm trong course data không
    
    Returns:
        Chuỗi kết quả kết hợp hoặc None nếu không tìm thấy
    """
    threshold = threshold or config["qdrant"]["threshold"]
    max_results = max_results or config["qdrant"]["max_results"]
    
    query_embedding = get_embedding(query)
    if not query_embedding:
        return None
    
    all_results = []
    
    # 1. Tìm kiếm trong FAQ collection
    try:
        faq_results = search_in_collection(
            query_embedding, faq_collection_name, threshold, max_results
        )
        
        if faq_results:
            # Debug log disabled for clean output
            # print(f"\n **Tìm thấy {len(faq_results)} FAQ phù hợp:**")
            # for idx, (score, payload) in enumerate(faq_results, start=1):
            #     print(f"FAQ {idx}:  Score: {score:.4f}\n    {payload.get('text', '')}\n")
            pass
            
            # Thêm vào kết quả với prefix
            for score, payload in faq_results:
                all_results.append(f"FAQ: {payload.get('text', '')}")
                
    except Exception as e:
        print(f" Lỗi search FAQ: {e}")
    
    # 2. Tìm kiếm trong course collection (nếu được bật)
    if include_courses and config.get("course_processing", {}).get("enable_course_search", True):
        course_results = search_courses(query)
        
        if course_results:
            # Thêm kết quả khóa học
            for score, course_info in course_results:
                all_results.append(f"KHÓA HỌC ĐỀ XUẤT: {course_info}")
    
    # 3. Kết hợp kết quả
    if all_results:
        combined_result = "\n\n".join(all_results)
        return combined_result
    
    return None

# Backward compatibility function
def search_answer_legacy(query, threshold=config["qdrant"]["threshold"], max_results=config["qdrant"]["max_results"]):
    """Legacy function để tương thích với code cũ"""
    return search_answer(query, threshold, max_results, include_courses=False)
