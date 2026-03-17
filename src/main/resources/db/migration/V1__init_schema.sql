CREATE TABLE app_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    mobile VARCHAR(20),
    city VARCHAR(80),
    pincode VARCHAR(12),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_user_id UNIQUE (user_id),
    CONSTRAINT uq_app_user_email UNIQUE (email)
);

CREATE TABLE book (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(160) NOT NULL,
    author VARCHAR(160),
    publisher VARCHAR(160),
    cover_page VARCHAR(500),
    isbn_no VARCHAR(32),
    keywords TEXT,
    mode VARCHAR(20) NOT NULL,
    available BIT(1) NOT NULL DEFAULT b'1',
    owner_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_book PRIMARY KEY (id),
    CONSTRAINT fk_book_owner FOREIGN KEY (owner_id) REFERENCES app_user (id)
);

CREATE INDEX idx_book_owner ON book (owner_id);
CREATE INDEX idx_book_mode_available ON book (mode, available);

CREATE TABLE book_request (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    request_type VARCHAR(20) NOT NULL,
    no_of_weeks INT,
    status VARCHAR(40) NOT NULL,
    requested_date DATETIME(6) NOT NULL,
    updated_date DATETIME(6) NOT NULL,
    CONSTRAINT pk_book_request PRIMARY KEY (id),
    CONSTRAINT fk_request_sender FOREIGN KEY (sender_id) REFERENCES app_user (id),
    CONSTRAINT fk_request_receiver FOREIGN KEY (receiver_id) REFERENCES app_user (id),
    CONSTRAINT fk_request_book FOREIGN KEY (book_id) REFERENCES book (id)
);

CREATE INDEX idx_request_sender ON book_request (sender_id);
CREATE INDEX idx_request_receiver ON book_request (receiver_id);
CREATE INDEX idx_request_book ON book_request (book_id);
CREATE INDEX idx_request_status ON book_request (status);

CREATE TABLE user_message (
    id BIGINT NOT NULL AUTO_INCREMENT,
    message_body TEXT NOT NULL,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    sent_at DATETIME(6) NOT NULL,
    read_at DATETIME(6),
    CONSTRAINT pk_user_message PRIMARY KEY (id),
    CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES app_user (id),
    CONSTRAINT fk_message_receiver FOREIGN KEY (receiver_id) REFERENCES app_user (id)
);

CREATE INDEX idx_message_sender ON user_message (sender_id);
CREATE INDEX idx_message_receiver ON user_message (receiver_id);
CREATE INDEX idx_message_sent_at ON user_message (sent_at);
