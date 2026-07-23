CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(50) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    created_at DATE NOT NULL,
    updated_at DATE NOT NULL,
    role VARCHAR(30) NOT NULL

);

CREATE TABLE rooms (
   id BIGSERIAL PRIMARY KEY,
   number VARCHAR(20) NOT NULL UNIQUE,
   type VARCHAR(30) NOT NULL,
   capacity INTEGER NOT NULL,
   price_one_night INTEGER NOT NULL

);

ALTER TABLE reservations ADD CONSTRAINT reservations_user_id_fk FOREIGN KEY (user_id) REFERENCES users(id);

ALTER TABLE reservations ADD CONSTRAINT reservations_room_id_fk FOREIGN KEY (room_id) REFERENCES rooms(id);
