CREATE TABLE documents (
  id UUID PRIMARY KEY,
  filename VARCHAR(255) NOT NULL,
  file_path VARCHAR(1024) NOT NULL,
  total_pages INTEGER,
  file_size BIGINT NOT NULL,
  ingestion_status VARCHAR(32) NOT NULL,
  uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,
  progress INTEGER DEFAULT 0,
  error_message TEXT
);
CREATE TABLE document_chunks (
  id UUID PRIMARY KEY,
  document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  chunk_index INTEGER NOT NULL,
  page_number INTEGER,
  start_page INTEGER,
  end_page INTEGER,
  section VARCHAR(255),
  content TEXT NOT NULL
);
CREATE INDEX idx_document_chunks_document ON document_chunks(document_id);

CREATE TABLE chat_sessions (
  id UUID PRIMARY KEY,
  document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE TABLE chat_messages (
  id UUID PRIMARY KEY,
  session_id UUID NOT NULL REFERENCES chat_sessions(id) ON DELETE CASCADE,
  question TEXT NOT NULL,
  answer TEXT,
  model_name VARCHAR(128),
  response_time_ms BIGINT,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
