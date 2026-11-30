CREATE TABLE IF NOT EXISTS persons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    age INT NOT NULL
);

CREATE TABLE IF NOT EXISTS bootcamp_persons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_person BIGINT NOT NULL,
    id_bootcamp BIGINT NOT NULL,
    CONSTRAINT fk_bootcamp_persons_person FOREIGN KEY (id_person) REFERENCES persons(id),
    CONSTRAINT uq_bootcamp_person UNIQUE (id_person, id_bootcamp)
)
