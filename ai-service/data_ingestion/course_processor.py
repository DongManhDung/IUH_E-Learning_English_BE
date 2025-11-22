"""
Course Data Processor Module
============================
Module xử lý dữ liệu khóa học cho hệ thống AI e-learning
"""

import json
import os
import re
from typing import List, Dict, Any
from concurrent.futures import ThreadPoolExecutor, as_completed
from tqdm import tqdm

# Constants for course data processing
COURSE_CHUNK_SIZE = 300  # Kích thước chunk cho course content
MAX_WORKERS = 5  # Số luồng tối đa

class CourseDataProcessor:
    """Class xử lý dữ liệu khóa học"""
    
    def __init__(self):
        self.global_id_counter = 1
    
    def generate_sequential_id(self) -> int:
        """Tạo ID tự tăng mà không bị trùng"""
        unique_id = self.global_id_counter
        self.global_id_counter += 1
        return unique_id
    
    def clean_text(self, text: str) -> str:
        """Làm sạch và chuẩn hóa text"""
        if not text:
            return ""
        
        # Loại bỏ các ký tự đặc biệt và chuẩn hóa khoảng trắng
        text = re.sub(r'\s+', ' ', text)
        text = re.sub(r'(?<=\w)- (?=\w)', '', text)
        text = text.strip()
        return text
    
    def create_course_searchable_text(self, course: Dict[str, Any]) -> str:
        """Tạo text có thể search được từ thông tin khóa học"""
        searchable_parts = []
        
        # Thêm title
        if course.get('title'):
            searchable_parts.append(f"Khóa học: {course['title']}")
        
        # Thêm description
        if course.get('description'):
            searchable_parts.append(f"Mô tả: {course['description']}")
        
        # Thêm level (hỗ trợ cả 2 field names)
        level = course.get('level') or course.get('trình_độ_yêu_cầu', '')
        if level:
            searchable_parts.append(f"Trình độ: {level}")
        
        # Thêm duration (hỗ trợ cả 2 field names)
        duration = course.get('duration') or course.get('thời_lượng', '')
        if duration:
            searchable_parts.append(f"Thời lượng: {duration}")
        
        # Thêm rating
        if course.get('rating'):
            searchable_parts.append(f"Đánh giá: {course['rating']}/5 sao")
        
        return " | ".join(searchable_parts)
    
    def chunk_course_text(self, text: str, chunk_size: int = COURSE_CHUNK_SIZE) -> List[str]:
        """Chia nhỏ text của khóa học thành các chunk"""
        if len(text) <= chunk_size:
            return [text]
        
        chunks = []
        while len(text) > chunk_size:
            # Tìm điểm cắt tối ưu (sau dấu câu hoặc khoảng trắng)
            match = re.search(r'([.!?\|])\s', text[:chunk_size][::-1])
            if match:
                cut_index = chunk_size - match.start() - 1
            else:
                space_index = text[:chunk_size].rfind(' ')
                cut_index = space_index if space_index != -1 else chunk_size
            
            chunks.append(text[:cut_index].strip())
            text = text[cut_index+1:].lstrip()
        
        if text.strip():
            chunks.append(text.strip())
        
        return chunks
    
    def process_single_course(self, course: Dict[str, Any]) -> List[Dict[str, Any]]:
        """Xử lý một khóa học thành các chunk có thể index được"""
        # Tạo searchable text
        searchable_text = self.create_course_searchable_text(course)
        cleaned_text = self.clean_text(searchable_text)
        
        # Chia thành chunks
        chunks = self.chunk_course_text(cleaned_text)
        
        # Tạo các document cho từng chunk
        documents = []
        for i, chunk in enumerate(chunks):
            doc = {
                "id": self.generate_sequential_id(),
                "text": chunk,
                "metadata": {
                    "type": "course",
                    "course_title": course.get('title', ''),
                    "course_level": course.get('level') or course.get('trình_độ_yêu_cầu', ''),
                    "course_duration": course.get('duration') or course.get('thời_lượng', ''),
                    "course_rating": course.get('rating', 0),
                    "course_thumbnail": course.get('thumbnailURL', ''),
                    "course_url": course.get('urlWeb', ''),
                    "chunk_index": i,
                    "total_chunks": len(chunks)
                }
            }
            documents.append(doc)
        
        return documents
    
    def load_course_data(self, file_path: str) -> List[Dict[str, Any]]:
        """Load và xử lý dữ liệu khóa học từ file JSON"""
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                courses = json.load(f)
            
            print(f"Đã load {len(courses)} khóa học từ {file_path}")
            
            # Xử lý từng khóa học
            all_documents = []
            
            for i, course in enumerate(courses):
                try:
                    # Kiểm tra structure của course data
                    if not isinstance(course, dict):
                        print(f" Course {i+1} không phải là dict, bỏ qua")
                        continue
                    
                    # Tạo text content từ course data
                    title = course.get('title', f'Course {i+1}')
                    description = course.get('description', '')
                    level = course.get('level') or course.get('trình_độ_yêu_cầu', 'Unknown')
                    duration = course.get('duration') or course.get('thời_lượng', 'Unknown')
                    rating = course.get('rating', 0)
                    thumbnail = course.get('thumbnailURL', '')
                    url_web = course.get('urlWeb', '')
                    
                    # Tạo searchable text
                    searchable_parts = []
                    if title:
                        searchable_parts.append(f"Khóa học: {title}")
                    if description:
                        searchable_parts.append(f"Mô tả: {description}")
                    if level:
                        searchable_parts.append(f"Trình độ: {level}")
                    if duration:
                        searchable_parts.append(f"Thời lượng: {duration}")
                    if rating:
                        searchable_parts.append(f"Đánh giá: {rating}/5 sao")
                    
                    full_text = " | ".join(searchable_parts)
                    
                    if not full_text.strip():
                        print(f" Course {i+1} không có nội dung text, bỏ qua")
                        continue
                    
                    # Chia thành chunks
                    chunks = self.chunk_course_text(full_text)
                    
                    for chunk_idx, chunk in enumerate(chunks):
                        if chunk.strip():
                            doc = {
                                "id": self.generate_sequential_id(),
                                "text": chunk,
                                "metadata": {
                                    "type": "course",
                                    "course_title": title,
                                    "course_level": level,
                                    "course_duration": duration,
                                    "course_rating": rating,
                                    "course_thumbnail": thumbnail,
                                    "course_url": url_web,
                                    "chunk_index": chunk_idx,
                                    "total_chunks": len(chunks),
                                    "original_index": i
                                }
                            }
                            all_documents.append(doc)
                
                except Exception as e:
                    print(f" Lỗi khi xử lý course {i+1}: {e}")
                    continue
            
            print(f"Đã tạo {len(all_documents)} documents từ {len(courses)} khóa học")
            return all_documents
            
        except FileNotFoundError:
            print(f" Không tìm thấy file: {file_path}")
            return []
        except json.JSONDecodeError as e:
            print(f" Lỗi đọc JSON: {e}")
            return []
        except Exception as e:
            print(f" Lỗi không xác định: {e}")
            return []
    
    def get_course_summary(self, documents: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Tạo summary thống kê về course data"""
        if not documents:
            return {}
        
        # Thống kê theo level
        level_stats = {}
        course_titles = set()
        total_chunks = len(documents)
        
        for doc in documents:
            metadata = doc.get('metadata', {})
            level = metadata.get('course_level', 'unknown')
            title = metadata.get('course_title', '')
            
            level_stats[level] = level_stats.get(level, 0) + 1
            if title:
                course_titles.add(title)
        
        return {
            "total_courses": len(course_titles),
            "total_chunks": total_chunks,
            "level_distribution": level_stats,
            "avg_chunks_per_course": round(total_chunks / len(course_titles), 2) if course_titles else 0
        }

# Utility functions để sử dụng trong data_loader
def load_course_json(file_path: str) -> List[Dict[str, Any]]:
    """Function tiện ích để load course data"""
    processor = CourseDataProcessor()
    return processor.load_course_data(file_path)

def get_course_data_summary(documents: List[Dict[str, Any]]) -> Dict[str, Any]:
    """Function tiện ích để lấy summary"""
    processor = CourseDataProcessor()
    return processor.get_course_summary(documents)