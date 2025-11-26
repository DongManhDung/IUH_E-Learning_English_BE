"""
Course Data Loader
==================
Script để load dữ liệu khóa học vào Qdrant Vector Database
"""

from qdrant_client import QdrantClient
from qdrant_client.models import Distance, VectorParams, PointStruct
import os
import yaml
import time
from google import genai
from tqdm import tqdm
from concurrent.futures import ThreadPoolExecutor, as_completed
import sys

# Import course processor
from course_processor import load_course_json, get_course_data_summary

# Constants
BATCH_SIZE = 100  # Kích thước batch cho upsert
MAX_WORKERS = 5   # Số luồng tối đa

def get_embedding(text, api_key, model_name):
    """Tạo embedding cho text sử dụng Google Gemini"""
    try:
        client = genai.Client(api_key=api_key)
        result = client.models.embed_content(
            model=model_name,
            contents=text
        )
        return list(map(float, result.embeddings[0].values))
    except Exception as e:
        print(f" Lỗi tạo embedding: {e}")
        return None

def process_document_embedding(doc, api_key, model_name):
    """Xử lý embedding cho một document"""
    try:
        embedding = get_embedding(doc["text"], api_key, model_name)
        if embedding:
            return PointStruct(
                id=doc["id"], 
                vector=embedding, 
                payload={
                    "text": doc["text"],
                    "type": doc["metadata"]["type"],
                    "course_title": doc["metadata"]["course_title"],
                    "course_level": doc["metadata"]["course_level"],
                    "course_duration": doc["metadata"]["course_duration"],
                    "course_rating": doc["metadata"]["course_rating"],
                    "course_thumbnail": doc["metadata"]["course_thumbnail"],
                    "course_url": doc["metadata"].get("course_url", ""),
                    "chunk_index": doc["metadata"]["chunk_index"],
                    "total_chunks": doc["metadata"]["total_chunks"]
                }
            )
    except Exception as e:
        print(f"Lỗi xử lý document {doc.get('id', 'unknown')}: {e}")
    return None

def wait_for_qdrant(client, max_retries=5, delay=10):
    """Đợi Qdrant sẵn sàng với retry logic"""
    for attempt in range(max_retries):
        try:
            print(f"Thử kết nối Qdrant (lần {attempt + 1}/{max_retries})")
            client.get_collections()
            print(" Qdrant đã sẵn sàng!")
            return True
        except Exception as e:
            print(f" Lần {attempt + 1} thất bại: {e}")
            if attempt < max_retries - 1:
                print(f" Đợi {delay}s trước khi thử lại...")
                time.sleep(delay)
            else:
                print(" Không thể kết nối đến Qdrant sau nhiều lần thử!")
                return False
    return False

def main():
    """Main function để load course data"""
    print(" Bắt đầu load dữ liệu khóa học...")
    
    # Load config
    CONFIG_PATH = os.path.join(os.path.dirname(__file__), "../config/config.yaml")
    try:
        with open(CONFIG_PATH, "r", encoding="utf-8") as f:
            config = yaml.safe_load(f)
    except Exception as e:
        print(f" Lỗi đọc config: {e}")
        return
    
    # Kiểm tra environment
    RUNNING_IN_DOCKER = os.getenv("DOCKERIZED", "false").lower() == "true"
    
    # Cấu hình Qdrant host
    if RUNNING_IN_DOCKER:
        qdrant_host = "http://qdrant:6333"
    else:
        qdrant_host = config["qdrant"]["host"]
    
    print(f" Kết nối tới Qdrant: {qdrant_host}")
    
    # Kết nối Qdrant với retry
    try:
        client = QdrantClient(qdrant_host, timeout=60)  # Tăng timeout lên 60s
        
        # Đợi Qdrant sẵn sàng
        if not wait_for_qdrant(client):
            print(" Không thể kết nối đến Qdrant, thoát")
            return
        
        collection_name = config["qdrant"]["course_collection_name"]
        vector_size = config["embedding_model"]["vector_size"]
        
        print(f" Collection: {collection_name}")
        
        # Tạo collection mới cho course data
        client.recreate_collection(
            collection_name=collection_name,
            vectors_config=VectorParams(size=vector_size, distance=Distance.COSINE),
        )
        print("Đã tạo course collection mới trong Qdrant")
        
    except Exception as e:
        print(f"Lỗi kết nối Qdrant: {e}")
        return
    
    # Load course data
    data_path = config['data_input']['path']
    course_file = config['data_input']['course_data_file']
    course_file_path = os.path.join(data_path, course_file)
    
    print(f" Đọc course data từ: {course_file_path}")
    
    try:
        course_documents = load_course_json(course_file_path)
        if not course_documents:
            print(" Không có dữ liệu course để xử lý")
            return
        
        # In thống kê
        summary = get_course_data_summary(course_documents)
        print(" Thống kê course data:")
        print(f"   - Tổng số khóa học: {summary.get('total_courses', 0)}")
        print(f"   - Tổng số chunks: {summary.get('total_chunks', 0)}")
        print(f"   - Trung bình chunks/khóa học: {summary.get('avg_chunks_per_course', 0)}")
        print(f"   - Phân bố theo level: {summary.get('level_distribution', {})}")
        
    except Exception as e:
        print(f" Lỗi load course data: {e}")
        return
    
    # Tạo embeddings
    # Get API key from environment variable or config
    api_key = os.getenv("GEMINI_API_KEY") or config["gemini"]["api_key"]
    model_name = config["embedding_model"]["name"]
    
    print(" Tạo embeddings cho course data...")
    
    points = []
    failed_count = 0
    
    # Sử dụng ThreadPoolExecutor để xử lý song song
    with ThreadPoolExecutor(max_workers=MAX_WORKERS) as executor:
        futures = {
            executor.submit(process_document_embedding, doc, api_key, model_name): doc 
            for doc in course_documents
        }
        
        for future in tqdm(as_completed(futures), total=len(futures), desc="🔄 Tạo embeddings"):
            result = future.result()
            if result:
                points.append(result)
            else:
                failed_count += 1
    
    print(f" Đã tạo {len(points)} embeddings thành công")
    if failed_count > 0:
        print(f"  {failed_count} documents bị lỗi khi tạo embedding")
    
    # Upsert vào Qdrant
    if points:
        print(" Upload dữ liệu vào Qdrant...")
        
        try:
            # Upload theo batch
            for i in tqdm(range(0, len(points), BATCH_SIZE), desc=" Upload batches"):
                batch = points[i:i + BATCH_SIZE]
                client.upsert(collection_name=collection_name, points=batch)
            
            print(" Dữ liệu course đã được lưu vào Qdrant thành công!")
            
            # Tạo flag file
            BASE_DIR = os.path.dirname(os.path.abspath(__file__))
            FLAG_FILE = os.path.join(BASE_DIR, "course_data_loader_done.flag")
            
            with open(FLAG_FILE, "w", encoding="utf-8") as f:
                f.write(f"Course data loading completed\n")
                f.write(f"Total courses: {summary.get('total_courses', 0)}\n")
                f.write(f"Total chunks: {len(points)}\n")
                f.write(f"Collection: {collection_name}\n")
            
            print(f" Flag file tạo tại: {FLAG_FILE}")
            
        except Exception as e:
            print(f" Lỗi upload vào Qdrant: {e}")
            return
    else:
        print(" Không có dữ liệu để upload vào Qdrant")

if __name__ == "__main__":
    main()