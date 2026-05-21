--
-- PostgreSQL database dump (Cleaned)
--

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';
SET default_table_access_method = heap;

--
-- Створення таблиць
--

CREATE TABLE public.booking_services (
    bs_id integer NOT NULL,
    booking_id integer,
    service_id integer,
    quantity integer DEFAULT 1
);
ALTER TABLE public.booking_services OWNER TO postgres;

CREATE SEQUENCE public.booking_services_bs_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.booking_services_bs_id_seq OWNER TO postgres;
ALTER SEQUENCE public.booking_services_bs_id_seq OWNED BY public.booking_services.bs_id;

CREATE TABLE public.bookings (
    booking_id integer NOT NULL,
    client_id integer,
    room_id integer,
    check_in_date date NOT NULL,
    check_out_date date NOT NULL,
    status character varying(20) DEFAULT 'Confirmed'::character varying,
    total_price numeric(10,2),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_dates CHECK ((check_out_date > check_in_date))
);
ALTER TABLE public.bookings OWNER TO postgres;

CREATE SEQUENCE public.bookings_booking_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.bookings_booking_id_seq OWNER TO postgres;
ALTER SEQUENCE public.bookings_booking_id_seq OWNED BY public.bookings.booking_id;

CREATE TABLE public.clients (
    client_id integer NOT NULL,
    full_name character varying(100) NOT NULL,
    passport_data character varying(20) NOT NULL,
    phone character varying(20),
    email character varying(100),
    dob date
);
ALTER TABLE public.clients OWNER TO postgres;

CREATE SEQUENCE public.clients_client_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.clients_client_id_seq OWNER TO postgres;
ALTER SEQUENCE public.clients_client_id_seq OWNED BY public.clients.client_id;

CREATE TABLE public.payments (
    payment_id integer NOT NULL,
    booking_id integer,
    amount numeric(10,2) NOT NULL,
    payment_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    payment_method character varying(50)
);
ALTER TABLE public.payments OWNER TO postgres;

CREATE SEQUENCE public.payments_payment_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.payments_payment_id_seq OWNER TO postgres;
ALTER SEQUENCE public.payments_payment_id_seq OWNED BY public.payments.payment_id;

CREATE TABLE public.room_types (
    room_type_id integer NOT NULL,
    type_name character varying(50) NOT NULL,
    base_price numeric(10,2) NOT NULL,
    description text,
    capacity integer,
    amenities text,
    CONSTRAINT room_types_capacity_check CHECK ((capacity > 0))
);
ALTER TABLE public.room_types OWNER TO postgres;

CREATE SEQUENCE public.room_types_room_type_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.room_types_room_type_id_seq OWNER TO postgres;
ALTER SEQUENCE public.room_types_room_type_id_seq OWNED BY public.room_types.room_type_id;

CREATE TABLE public.rooms (
    room_id integer NOT NULL,
    room_number character varying(10) NOT NULL,
    room_type_id integer,
    floor integer,
    status character varying(20) DEFAULT 'Available'::character varying,
    CONSTRAINT rooms_status_check CHECK (((status)::text = ANY ((ARRAY['Available'::character varying, 'Occupied'::character varying, 'Cleaning'::character varying, 'Booked'::character varying])::text[])))
);
ALTER TABLE public.rooms OWNER TO postgres;

CREATE SEQUENCE public.rooms_room_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.rooms_room_id_seq OWNER TO postgres;
ALTER SEQUENCE public.rooms_room_id_seq OWNED BY public.rooms.room_id;

CREATE TABLE public.services (
    service_id integer NOT NULL,
    service_name character varying(100) NOT NULL,
    price numeric(10,2) NOT NULL
);
ALTER TABLE public.services OWNER TO postgres;

CREATE SEQUENCE public.services_service_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.services_service_id_seq OWNER TO postgres;
ALTER SEQUENCE public.services_service_id_seq OWNED BY public.services.service_id;

CREATE TABLE public.staff (
    staff_id integer NOT NULL,
    full_name character varying(100) NOT NULL,
    "position" character varying(50) NOT NULL,
    schedule text
);
ALTER TABLE public.staff OWNER TO postgres;

CREATE SEQUENCE public.staff_staff_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;
ALTER SEQUENCE public.staff_staff_id_seq OWNER TO postgres;
ALTER SEQUENCE public.staff_staff_id_seq OWNED BY public.staff.staff_id;

CREATE TABLE public.users (
    id SERIAL PRIMARY KEY,
    username character varying(255) NOT NULL UNIQUE,
    password character varying(255) NOT NULL,
    role character varying(50) NOT NULL
);

ALTER TABLE ONLY public.booking_services ALTER COLUMN bs_id SET DEFAULT nextval('public.booking_services_bs_id_seq'::regclass);
ALTER TABLE ONLY public.bookings ALTER COLUMN booking_id SET DEFAULT nextval('public.bookings_booking_id_seq'::regclass);
ALTER TABLE ONLY public.clients ALTER COLUMN client_id SET DEFAULT nextval('public.clients_client_id_seq'::regclass);
ALTER TABLE ONLY public.payments ALTER COLUMN payment_id SET DEFAULT nextval('public.payments_payment_id_seq'::regclass);
ALTER TABLE ONLY public.room_types ALTER COLUMN room_type_id SET DEFAULT nextval('public.room_types_room_type_id_seq'::regclass);
ALTER TABLE ONLY public.rooms ALTER COLUMN room_id SET DEFAULT nextval('public.rooms_room_id_seq'::regclass);
ALTER TABLE ONLY public.services ALTER COLUMN service_id SET DEFAULT nextval('public.services_service_id_seq'::regclass);
ALTER TABLE ONLY public.staff ALTER COLUMN staff_id SET DEFAULT nextval('public.staff_staff_id_seq'::regclass);

--
-- Заповнення даними (COPY)
--

COPY public.booking_services (bs_id, booking_id, service_id, quantity) FROM stdin;
1	2	1	5
2	3	2	1
\.

COPY public.bookings (booking_id, client_id, room_id, check_in_date, check_out_date, status, total_price, created_at) FROM stdin;
1	1	1	2023-10-01	2023-10-05	Completed	4800.00	2025-11-30 13:43:31.342271
2	2	2	2023-11-25	2023-12-05	Confirmed	12000.00	2025-11-30 13:43:31.342271
3	3	6	2023-12-20	2023-12-25	Confirmed	17500.00	2025-11-30 13:43:31.342271
\.

COPY public.clients (client_id, full_name, passport_data, phone, email, dob) FROM stdin;
1	Шевченко Андрій Миколайович	AB123456	+380501234567	shevchenko@email.com	1985-05-12
2	Бойко Юлія Володимирівна	CD654321	+380679876543	boyko.j@email.com	1992-08-23
3	Ткаченко Сергій Іванович	EF112233	+380631112233	serg.tkach@email.com	1978-11-30
4	Мельник Ірина Олександрівна	GH445566	+380995556677	melnyk.i@email.com	1995-02-14
5	Вася Пупкін Андрійович 11111111	38000000000	\N	\N	\N
\.

COPY public.payments (payment_id, booking_id, amount, payment_date, payment_method) FROM stdin;
1	1	4800.00	2023-10-01 14:00:00	Cash
2	2	6000.00	2023-11-25 12:30:00	Credit Card
3	2	6000.00	2023-11-26 09:00:00	Credit Card
4	3	5000.00	2023-11-20 10:00:00	Bank Transfer
5	1	1000.00	2025-11-30 13:46:37.278659	Картка
\.

COPY public.room_types (room_type_id, type_name, base_price, description, capacity, amenities) FROM stdin;
1	Standard	1200.00	Затишний номер для двох	2	Wi-Fi, TV, Кондиціонер, Душ
2	Semi-Suite	1800.00	Просторий номер з зоною відпочинку	3	Wi-Fi, TV, Кондиціонер, Міні-бар, Балкон
3	Lux	3500.00	Номер підвищеного комфорту	2	Wi-Fi, 4K TV, Джакузі, Міні-бар, Вид на море, Сейф
4	Family	2200.00	Великий номер для сім’ї	4	Wi-Fi, TV, Кухня, Два ліжка, Ігрова зона
\.

COPY public.rooms (room_id, room_number, room_type_id, floor, status) FROM stdin;
1	101	1	1	Available
2	102	1	1	Occupied
3	103	1	1	Cleaning
4	201	2	2	Available
5	202	2	2	Available
6	301	3	3	Booked
7	401	4	4	Available
\.

COPY public.services (service_id, service_name, price) FROM stdin;
1	Сніданок у ліжко	250.00
2	Трансфер до аеропорту	500.00
3	SPA-процедури	1200.00
4	Додаткове прибирання	300.00
5	Прання одягу	150.00
\.

COPY public.staff (staff_id, full_name, "position", schedule) FROM stdin;
1	Петренко Олена Сергіївна	Адміністратор	Пн-Пт, 09:00 - 18:00
2	Коваленко Ігор Васильович	Менеджер	Пн-Пт, 10:00 - 19:00
3	Сидорова Марія Іванівна	Покоївка	Змінний графік 2/2
4	Дмитренко Олег Петрович	Охоронець	Нічна зміна 20:00 - 08:00
\.

--
-- Оновлення сиквенсів (Лічильників ID)
--

SELECT pg_catalog.setval('public.booking_services_bs_id_seq', 2, true);
SELECT pg_catalog.setval('public.bookings_booking_id_seq', 3, true);
SELECT pg_catalog.setval('public.clients_client_id_seq', 7, true);
SELECT pg_catalog.setval('public.payments_payment_id_seq', 5, true);
SELECT pg_catalog.setval('public.room_types_room_type_id_seq', 4, true);
SELECT pg_catalog.setval('public.rooms_room_id_seq', 7, true);
SELECT pg_catalog.setval('public.services_service_id_seq', 5, true);
SELECT pg_catalog.setval('public.staff_staff_id_seq', 4, true);

--
-- Первинні ключі та унікальні обмеження (Primary & Unique Keys)
--

ALTER TABLE ONLY public.booking_services ADD CONSTRAINT booking_services_pkey PRIMARY KEY (bs_id);
ALTER TABLE ONLY public.bookings ADD CONSTRAINT bookings_pkey PRIMARY KEY (booking_id);
ALTER TABLE ONLY public.clients ADD CONSTRAINT clients_passport_data_key UNIQUE (passport_data);
ALTER TABLE ONLY public.clients ADD CONSTRAINT clients_pkey PRIMARY KEY (client_id);
ALTER TABLE ONLY public.payments ADD CONSTRAINT payments_pkey PRIMARY KEY (payment_id);
ALTER TABLE ONLY public.room_types ADD CONSTRAINT room_types_pkey PRIMARY KEY (room_type_id);
ALTER TABLE ONLY public.rooms ADD CONSTRAINT rooms_pkey PRIMARY KEY (room_id);
ALTER TABLE ONLY public.rooms ADD CONSTRAINT rooms_room_number_key UNIQUE (room_number);
ALTER TABLE ONLY public.services ADD CONSTRAINT services_pkey PRIMARY KEY (service_id);
ALTER TABLE ONLY public.staff ADD CONSTRAINT staff_pkey PRIMARY KEY (staff_id);

--
-- Зовнішні ключі (Foreign Keys)
--

ALTER TABLE ONLY public.booking_services
    ADD CONSTRAINT booking_services_booking_id_fkey FOREIGN KEY (booking_id) REFERENCES public.bookings(booking_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.booking_services
    ADD CONSTRAINT booking_services_service_id_fkey FOREIGN KEY (service_id) REFERENCES public.services(service_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_client_id_fkey FOREIGN KEY (client_id) REFERENCES public.clients(client_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_room_id_fkey FOREIGN KEY (room_id) REFERENCES public.rooms(room_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_booking_id_fkey FOREIGN KEY (booking_id) REFERENCES public.bookings(booking_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT rooms_room_type_id_fkey FOREIGN KEY (room_type_id) REFERENCES public.room_types(room_type_id) ON DELETE CASCADE;