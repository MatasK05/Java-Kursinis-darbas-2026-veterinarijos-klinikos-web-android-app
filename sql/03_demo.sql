-- NEPRIVALOMA. Administratorius vykdo tik tuščioje kursinis_mkam bazėje po 02_schema.sql.
-- Visi asmenys, įmonės ir adresai išgalvoti; el. paštui naudojamas example.test.
-- Visų demo naudotojų slaptažodis: Demo12345! (saugoma tik BCrypt santrauka).
-- Datos skaičiuojamos nuo importo dienos. Pakartotinis importas atmetamas,
-- klaida atšaukia visą duomenų įterpimą.
DROP PROCEDURE IF EXISTS kursinis_insert_demo;
DELIMITER //
CREATE PROCEDURE kursinis_insert_demo()
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    IF EXISTS (SELECT 1 FROM app_users) OR EXISTS (SELECT 1 FROM companies) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Demo importas galimas tik tuscioje bazeje. Esami duomenys nekeiciami.';
    END IF;
    START TRANSACTION;
    SET @hash = '$2a$12$V5vmUYu3iULBWzto6n0MHuf8/.4A1yyMNXn.xpwXiRTFiYmjeSEA2';
    SET @d = CURDATE();
    SET @created = NOW() - INTERVAL 30 DAY;

    -- Adresai ir įmonės
    INSERT INTO addresses (street,city,postal_code,country,latitude,longitude) VALUES ('Gedimino pr. 10','Vilnius','01103','Lietuva',54.6872,25.2797);
    SET @a1 = LAST_INSERT_ID();
    INSERT INTO addresses (street,city,postal_code,country,latitude,longitude) VALUES ('Laisvės al. 50','Kaunas','44309','Lietuva',54.8985,23.9036);
    SET @a2 = LAST_INSERT_ID();
    INSERT INTO addresses (street,city,postal_code,country,latitude,longitude) VALUES ('Tiltų g. 5','Klaipėda','91246','Lietuva',55.7033,21.1443);
    SET @a3 = LAST_INSERT_ID();
    INSERT INTO addresses (street,city,postal_code,country,latitude,longitude) VALUES ('Žirmūnų g. 70','Vilnius','09124','Lietuva',54.7090,25.3010);
    SET @a4 = LAST_INSERT_ID();

    INSERT INTO companies (company_name,company_code,description,web_site,phone_number,address_id)
    VALUES ('Laiminga letena','LL-001','Šunų ir kačių kirpimas, maudymas ir auklės paslaugos.','https://laiminga-letena.example.test','+37060000001',@a1);
    SET @co1 = LAST_INSERT_ID();
    INSERT INTO companies (company_name,company_code,description,web_site,phone_number,address_id)
    VALUES ('Sveikas snukutis','SS-002','Veterinarijos klinika: konsultacijos, skiepai, tyrimai.','https://sveikas-snukutis.example.test','+37060000002',@a2);
    SET @co2 = LAST_INSERT_ID();
    INSERT INTO companies (company_name,company_code,description,web_site,phone_number,address_id)
    VALUES ('Letenų akademija','LA-003','Šunų dresūra ir vedžiojimas grupėse.',NULL,'+37060000003',@a3);
    SET @co3 = LAST_INSERT_ID();
    INSERT INTO companies (company_name,company_code,description,web_site,phone_number,address_id)
    VALUES ('Auklė Rūta','AR-004','Gyvūnų auklė: vedžiojimas ir priežiūra savo namuose.',NULL,'+37060000004',@a4);
    SET @co4 = LAST_INSERT_ID();

    -- Administratorius
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_admin',@hash,'Lina','Kazlauskaitė','demo_admin@example.test',NULL,b'0',@created,@created);
    SET @admin = LAST_INSERT_ID();
    INSERT INTO admins (id) VALUES (@admin);

    -- Įmonių vadovai
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_vadovas1',@hash,'Andrius','Vaitkus','demo_vadovas1@example.test','+37061111111',b'0',@created,@created);
    SET @m1 = LAST_INSERT_ID();
    INSERT INTO managers (id,company_id) VALUES (@m1,@co1);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_vadovas2',@hash,'Rūta','Stankevičienė','demo_vadovas2@example.test','+37061111112',b'0',@created,@created);
    SET @m2 = LAST_INSERT_ID();
    INSERT INTO managers (id,company_id) VALUES (@m2,@co2);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_vadovas3',@hash,'Darius','Paulauskas','demo_vadovas3@example.test',NULL,b'0',@created,@created);
    SET @m3 = LAST_INSERT_ID();
    INSERT INTO managers (id,company_id) VALUES (@m3,@co3);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_vadovas4',@hash,'Vytautas','Mockus','demo_vadovas4@example.test',NULL,b'0',@created,@created);
    SET @m4 = LAST_INSERT_ID();
    INSERT INTO managers (id,company_id) VALUES (@m4,@co4);

    -- Prižiūrėtojai
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_rasa',@hash,'Rasa','Jonaitienė','demo_rasa@example.test','+37062222221',b'0',@created,@created);
    SET @e1 = LAST_INSERT_ID();
    INSERT INTO employees (id,company_id,position_name,specialization) VALUES (@e1,@co1,'Kirpėja','Šunų kirpimas');
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_tomas',@hash,'Tomas','Kairys','demo_tomas@example.test','+37062222222',b'0',@created,@created);
    SET @e2 = LAST_INSERT_ID();
    INSERT INTO employees (id,company_id,position_name,specialization) VALUES (@e2,@co1,'Auklė','Priežiūra namuose');
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_greta',@hash,'Greta','Urbonaitė','demo_greta@example.test','+37062222223',b'0',@created,@created);
    SET @e3 = LAST_INSERT_ID();
    INSERT INTO employees (id,company_id,position_name,specialization) VALUES (@e3,@co2,'Veterinarė','Smulkūs gyvūnai');
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_mantas',@hash,'Mantas','Žukauskas','demo_mantas@example.test','+37062222224',b'0',@created,@created);
    SET @e4 = LAST_INSERT_ID();
    INSERT INTO employees (id,company_id,position_name,specialization) VALUES (@e4,@co3,'Dresuotojas','Didelių šunų dresūra');
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_ruta',@hash,'Rūta','Mockutė','demo_ruta@example.test','+37062222225',b'0',@created,@created);
    SET @e5 = LAST_INSERT_ID();
    INSERT INTO employees (id,company_id,position_name,specialization) VALUES (@e5,@co4,'Auklė','Vedžiojimas');

    -- Gyvūnų savininkai
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_jonas',@hash,'Jonas','Petrauskas','demo_jonas@example.test','+37063333331',b'0',@created,@created);
    SET @c1 = LAST_INSERT_ID();
    INSERT INTO clients (id,city,latitude,longitude) VALUES (@c1,'Vilnius',54.6900,25.2700);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_ieva',@hash,'Ieva','Jankauskaitė','demo_ieva@example.test','+37063333332',b'0',@created,@created);
    SET @c2 = LAST_INSERT_ID();
    INSERT INTO clients (id,city,latitude,longitude) VALUES (@c2,'Kaunas',54.9000,23.9000);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_petras',@hash,'Petras','Kazlauskas','demo_petras@example.test',NULL,b'0',@created,@created);
    SET @c3 = LAST_INSERT_ID();
    INSERT INTO clients (id,city,latitude,longitude) VALUES (@c3,'Klaipėda',55.7100,21.1300);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_egle',@hash,'Eglė','Vasiliauskaitė','demo_egle@example.test',NULL,b'0',@created,@created);
    SET @c4 = LAST_INSERT_ID();
    INSERT INTO clients (id,city,latitude,longitude) VALUES (@c4,'Vilnius',54.7200,25.2600);
    INSERT INTO app_users (username,password_hash,first_name,surname,email,phone_number,is_blocked,date_created,date_modified)
    VALUES ('demo_blokuotas',@hash,'Karolis','Blokuotas','demo_blokuotas@example.test',NULL,b'1',@created,@created);
    SET @c5 = LAST_INSERT_ID();
    INSERT INTO clients (id,city,latitude,longitude) VALUES (@c5,'Vilnius',NULL,NULL);

    -- Gyvūnai
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c1,'Rikis','DOG','MEDIUM','Biglis','2020-04-12');
    SET @p1 = LAST_INSERT_ID();
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c1,'Murka','CAT','SMALL','Europinė','2019-09-01');
    SET @p2 = LAST_INSERT_ID();
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c2,'Bimas','DOG','LARGE','Labradoras','2018-02-20');
    SET @p3 = LAST_INSERT_ID();
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c2,'Pūkis','RABBIT','SMALL',NULL,'2022-06-15');
    SET @p4 = LAST_INSERT_ID();
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c3,'Reksas','DOG','LARGE','Vokiečių aviganis','2017-11-03');
    SET @p5 = LAST_INSERT_ID();
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c4,'Kakadu','BIRD','SMALL','Banguotoji papūgėlė','2021-03-08');
    SET @p6 = LAST_INSERT_ID();
    INSERT INTO pets (owner_id,pet_name,species,pet_size,breed,birthday) VALUES (@c5,'Lapė','CAT','MEDIUM',NULL,NULL);

    -- Paslaugos
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co1,'Šuns kirpimas','Maudymas, kirpimas ir nagų karpymas.','GROOMING',35.00,90,'AT_PROVIDER',b'1',b'0');
    SET @s1 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co1,'Kačių maudymas','Švelnus maudymas ir šukavimas.','GROOMING',25.00,60,'AT_PROVIDER',b'1',b'0');
    SET @s2 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co1,'Auklė namuose','Priežiūra kliento namuose, šėrimas ir žaidimai.','SITTING',15.00,120,'AT_CLIENT_HOME',b'1',b'0');
    SET @s3 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co2,'Veterinaro konsultacija','Apžiūra ir rekomendacijos.','VETERINARY',30.00,30,'AT_PROVIDER',b'1',b'0');
    SET @s4 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co2,'Skiepijimas','Pasiutligės ir kompleksiniai skiepai.','VETERINARY',20.00,30,'AT_PROVIDER',b'1',b'0');
    SET @s5 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co2,'Rentgeno tyrimas','Paslauga nebeteikiama, palikta dėl rezervacijų istorijos.','VETERINARY',45.00,60,'AT_PROVIDER',b'0',b'0');
    SET @s6 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co3,'Šunų dresūra','Individuali paklusnumo pamoka.','TRAINING',40.00,60,'OUTDOORS',b'1',b'0');
    SET @s7 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co3,'Grupinis vedžiojimas','Vedžiojimas mažoje grupėje.','WALKING',10.00,60,'OUTDOORS',b'1',b'0');
    SET @s8 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co4,'Vedžiojimas parke','Vedžiojimas Vingio parke.','WALKING',8.00,60,'OUTDOORS',b'1',b'0');
    SET @s9 = LAST_INSERT_ID();
    INSERT INTO services (company_id,service_name,description,service_type,price,duration_minutes,service_location,is_active,is_unavailable)
    VALUES (@co4,'Dienos viešbutis','Gyvūno priežiūra auklės namuose visą dieną.','BOARDING',25.00,480,'AT_PROVIDER',b'1',b'1');
    SET @s10 = LAST_INSERT_ID();

    INSERT INTO service_species (service_id,species) VALUES
        (@s1,'DOG'),(@s2,'CAT'),(@s3,'DOG'),(@s3,'CAT'),(@s3,'RABBIT'),
        (@s4,'DOG'),(@s4,'CAT'),(@s4,'RABBIT'),(@s4,'BIRD'),(@s4,'RODENT'),(@s4,'OTHER'),
        (@s5,'DOG'),(@s5,'CAT'),(@s6,'DOG'),(@s6,'CAT'),(@s6,'RABBIT'),
        (@s7,'DOG'),(@s8,'DOG'),(@s9,'DOG'),(@s10,'DOG'),(@s10,'CAT'),(@s10,'RABBIT'),(@s10,'BIRD');
    INSERT INTO service_sizes (service_id,pet_size) VALUES
        (@s1,'SMALL'),(@s1,'MEDIUM'),(@s1,'LARGE'),(@s2,'SMALL'),(@s2,'MEDIUM'),
        (@s3,'SMALL'),(@s3,'MEDIUM'),(@s3,'LARGE'),(@s4,'SMALL'),(@s4,'MEDIUM'),(@s4,'LARGE'),
        (@s5,'SMALL'),(@s5,'MEDIUM'),(@s5,'LARGE'),(@s6,'SMALL'),(@s6,'MEDIUM'),(@s6,'LARGE'),
        (@s7,'MEDIUM'),(@s7,'LARGE'),(@s8,'SMALL'),(@s8,'MEDIUM'),(@s8,'LARGE'),
        (@s9,'SMALL'),(@s9,'MEDIUM'),(@s10,'SMALL'),(@s10,'MEDIUM');
    INSERT INTO service_caretakers (service_id,employee_id) VALUES
        (@s1,@e1),(@s1,@e2),(@s2,@e1),(@s3,@e2),(@s4,@e3),(@s5,@e3),(@s6,@e3),
        (@s7,@e4),(@s8,@e4),(@s9,@e5),(@s10,@e5);

    -- Darbo laikas: darbo dienos, valandos, pertraukos, gyvūnų skaičius vienu metu
    INSERT INTO working_hours (employee_id,day_of_week,start_time,end_time,break_start,break_end,max_pets) VALUES
        (@e1,'MONDAY','09:00','17:00','12:00','13:00',1),(@e1,'TUESDAY','09:00','17:00','12:00','13:00',1),
        (@e1,'WEDNESDAY','09:00','17:00','12:00','13:00',1),(@e1,'THURSDAY','09:00','17:00','12:00','13:00',1),
        (@e1,'FRIDAY','09:00','15:00',NULL,NULL,1),(@e1,'SATURDAY','10:00','14:00',NULL,NULL,1),
        (@e2,'MONDAY','08:00','18:00','12:00','12:30',2),(@e2,'TUESDAY','08:00','18:00','12:00','12:30',2),
        (@e2,'WEDNESDAY','08:00','18:00','12:00','12:30',2),(@e2,'THURSDAY','08:00','18:00','12:00','12:30',2),
        (@e2,'FRIDAY','08:00','18:00','12:00','12:30',2),(@e2,'SATURDAY','09:00','15:00',NULL,NULL,2),
        (@e2,'SUNDAY','09:00','15:00',NULL,NULL,2),
        (@e3,'MONDAY','08:00','16:00','12:00','12:30',1),(@e3,'TUESDAY','08:00','16:00','12:00','12:30',1),
        (@e3,'WEDNESDAY','08:00','16:00','12:00','12:30',1),(@e3,'THURSDAY','08:00','16:00','12:00','12:30',1),
        (@e3,'FRIDAY','08:00','16:00','12:00','12:30',1),(@e3,'SATURDAY','09:00','13:00',NULL,NULL,1),
        (@e4,'MONDAY','09:00','18:00','13:00','14:00',3),(@e4,'TUESDAY','09:00','18:00','13:00','14:00',3),
        (@e4,'WEDNESDAY','09:00','18:00','13:00','14:00',3),(@e4,'THURSDAY','09:00','18:00','13:00','14:00',3),
        (@e4,'FRIDAY','09:00','18:00','13:00','14:00',3),(@e4,'SATURDAY','09:00','18:00','13:00','14:00',3),
        (@e4,'SUNDAY','09:00','18:00','13:00','14:00',3),
        (@e5,'MONDAY','08:00','20:00','13:00','14:00',2),(@e5,'TUESDAY','08:00','20:00','13:00','14:00',2),
        (@e5,'WEDNESDAY','08:00','20:00','13:00','14:00',2),(@e5,'THURSDAY','08:00','20:00','13:00','14:00',2),
        (@e5,'FRIDAY','08:00','20:00','13:00','14:00',2),(@e5,'SATURDAY','10:00','16:00',NULL,NULL,2),
        (@e5,'SUNDAY','10:00','16:00',NULL,NULL,2);

    -- Atostogos ir laikas, kai paslaugos neteikiamos
    INSERT INTO time_off (employee_id,start_time,end_time,time_off_type,reason) VALUES
        (@e2,TIMESTAMP(@d + INTERVAL 8 DAY,'00:00:00'),TIMESTAMP(@d + INTERVAL 11 DAY,'00:00:00'),'VACATION','Kasmetinės atostogos'),
        (@e3,TIMESTAMP(@d + INTERVAL 1 DAY,'13:00:00'),TIMESTAMP(@d + INTERVAL 1 DAY,'16:00:00'),'UNAVAILABLE','Mokymai'),
        (@e1,TIMESTAMP(@d + INTERVAL 15 DAY,'00:00:00'),TIMESTAMP(@d + INTERVAL 22 DAY,'00:00:00'),'VACATION','Atostogos');

    -- Rezervacijos visose būsenose
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c1,@p1,@s1,@e1,TIMESTAMP(@d - INTERVAL 10 DAY,'10:00:00'),TIMESTAMP(@d - INTERVAL 10 DAY,'11:30:00'),'COMPLETED','Trumpiau ausis.',@created);
    SET @r1 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c2,@p3,@s4,@e3,TIMESTAMP(@d - INTERVAL 7 DAY,'09:00:00'),TIMESTAMP(@d - INTERVAL 7 DAY,'09:30:00'),'COMPLETED','Šlubuoja kairė koja.',@created);
    SET @r2 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c3,@p5,@s8,@e4,TIMESTAMP(@d - INTERVAL 5 DAY,'09:00:00'),TIMESTAMP(@d - INTERVAL 5 DAY,'10:00:00'),'COMPLETED',NULL,@created);
    SET @r3 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c1,@p1,@s9,@e5,TIMESTAMP(@d - INTERVAL 3 DAY,'10:00:00'),TIMESTAMP(@d - INTERVAL 3 DAY,'11:00:00'),'COMPLETED',NULL,@created);
    SET @r4 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c4,@p6,@s4,@e3,TIMESTAMP(@d - INTERVAL 2 DAY,'10:00:00'),TIMESTAMP(@d - INTERVAL 2 DAY,'10:30:00'),'COMPLETED','Plunksnų priežiūra.',@created);
    SET @r5 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c2,@p4,@s6,@e3,TIMESTAMP(@d - INTERVAL 20 DAY,'11:00:00'),TIMESTAMP(@d - INTERVAL 20 DAY,'12:00:00'),'COMPLETED',NULL,@created);
    SET @r6 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c1,@p2,@s2,@e1,TIMESTAMP(@d - INTERVAL 1 DAY,'14:00:00'),TIMESTAMP(@d - INTERVAL 1 DAY,'15:00:00'),'CANCELLED','Atšaukta dėl ligos.',@created);
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c3,@p5,@s7,@e4,TIMESTAMP(@d - INTERVAL 4 DAY,'15:00:00'),TIMESTAMP(@d - INTERVAL 4 DAY,'16:00:00'),'REJECTED',NULL,@created);
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c1,@p1,@s3,@e2,TIMESTAMP(@d,'09:00:00'),TIMESTAMP(@d,'11:00:00'),'IN_PROGRESS','Raktai pas kaimyną.',@created);
    SET @r9 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c2,@p3,@s7,@e4,TIMESTAMP(@d + INTERVAL 2 DAY,'10:00:00'),TIMESTAMP(@d + INTERVAL 2 DAY,'11:00:00'),'CONFIRMED',NULL,@created);
    SET @r10 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c1,@p1,@s1,@e1,TIMESTAMP(@d + INTERVAL 3 DAY,'13:00:00'),TIMESTAMP(@d + INTERVAL 3 DAY,'14:30:00'),'CONFIRMED',NULL,@created);
    SET @r11 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c4,@p6,@s4,@e3,TIMESTAMP(@d + INTERVAL 1 DAY,'09:00:00'),TIMESTAMP(@d + INTERVAL 1 DAY,'09:30:00'),'PENDING',NULL,@created);
    SET @r12 = LAST_INSERT_ID();
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c3,@p5,@s8,@e4,TIMESTAMP(@d + INTERVAL 2 DAY,'09:00:00'),TIMESTAMP(@d + INTERVAL 2 DAY,'10:00:00'),'PENDING',NULL,@created);
    INSERT INTO reservations (client_id,pet_id,service_id,employee_id,start_time,end_time,status,notes,date_created) VALUES
        (@c1,@p2,@s2,@e1,TIMESTAMP(@d + INTERVAL 4 DAY,'10:00:00'),TIMESTAMP(@d + INTERVAL 4 DAY,'11:00:00'),'PENDING','Bijo plaukų džiovintuvo.',@created);

    -- Žinutės: dalis neperskaitytų
    INSERT INTO messages (reservation_id,sender_id,recipient_id,message_text,sent_at,read_at,is_edited,edited_at) VALUES
        (@r1,@c1,NULL,'Laba diena, ar galima trumpiau nukirpti ausis?',TIMESTAMP(@d - INTERVAL 11 DAY,'18:00:00'),TIMESTAMP(@d - INTERVAL 11 DAY,'19:00:00'),b'0',NULL),
        (@r1,@e1,@c1,'Žinoma, padarysime.',TIMESTAMP(@d - INTERVAL 11 DAY,'19:05:00'),TIMESTAMP(@d - INTERVAL 11 DAY,'20:00:00'),b'0',NULL),
        (@r9,@e2,@c1,'Atvykau, Rikis jau pavalgęs.',TIMESTAMP(@d,'09:10:00'),NULL,b'0',NULL),
        (@r9,@e2,@c1,'Einame pasivaikščioti.',TIMESTAMP(@d,'09:40:00'),NULL,b'1',TIMESTAMP(@d,'09:45:00')),
        (@r10,@c2,NULL,'Ar reikia atsinešti skanėstų?',TIMESTAMP(@d - INTERVAL 1 DAY,'10:00:00'),NULL,b'0',NULL),
        (@r11,@m1,@c1,'Primename apie rezervaciją.',TIMESTAMP(@d - INTERVAL 1 DAY,'12:00:00'),NULL,b'0',NULL),
        (@r12,@c4,NULL,'Kakadu pradėjo mažiau valgyti.',TIMESTAMP(@d - INTERVAL 1 DAY,'08:00:00'),NULL,b'0',NULL);

    -- Paslaugų vykdymo ataskaitos ir incidentai
    INSERT INTO service_reports (reservation_id,actual_start,actual_end,description,walked_km,is_fed) VALUES
        (@r1,TIMESTAMP(@d - INTERVAL 10 DAY,'10:05:00'),TIMESTAMP(@d - INTERVAL 10 DAY,'11:20:00'),'Išmaudytas, nukirptas, nukirpti nagai.',NULL,b'0'),
        (@r2,TIMESTAMP(@d - INTERVAL 7 DAY,'09:00:00'),TIMESTAMP(@d - INTERVAL 7 DAY,'09:35:00'),'Apžiūrėta koja, paskirtas tepalas.',NULL,b'0'),
        (@r3,TIMESTAMP(@d - INTERVAL 5 DAY,'09:00:00'),TIMESTAMP(@d - INTERVAL 5 DAY,'10:00:00'),'Vedžiojome pajūriu.',4.20,b'1'),
        (@r4,TIMESTAMP(@d - INTERVAL 3 DAY,'10:00:00'),TIMESTAMP(@d - INTERVAL 3 DAY,'11:00:00'),'Vingio parkas, žaidė su kitais šunimis.',3.50,b'1'),
        (@r9,TIMESTAMP(@d,'09:05:00'),NULL,'Pašerta, išvesta į lauką.',NULL,b'1');
    INSERT INTO incidents (reservation_id,reported_by,description,incident_status,date_created) VALUES
        (@r3,@e4,'Reksas nusitraukė pavadėlį, sugautas po 5 minučių.','CLEARED',TIMESTAMP(@d - INTERVAL 5 DAY,'09:30:00')),
        (@r9,@e2,'Bute rasta sudaužyta vaza, informuotas savininkas.','ONGOING',TIMESTAMP(@d,'09:20:00'));

    -- Atsiliepimai: savininkai vertina teikėją, prižiūrėtojai klientą ir gyvūną
    INSERT INTO reviews (reservation_id,author_id,rating,pet_behaviour_rating,review_comment,is_active,date_created) VALUES
        (@r1,@c1,5,NULL,'Puikiai nukirpo, Rikis laimingas.',b'1',TIMESTAMP(@d - INTERVAL 9 DAY,'10:00:00')),
        (@r1,@e1,5,4,'Malonus klientas, šuo kiek neramus.',b'1',TIMESTAMP(@d - INTERVAL 9 DAY,'12:00:00')),
        (@r2,@c2,4,NULL,'Gera konsultacija, teko palaukti.',b'1',TIMESTAMP(@d - INTERVAL 6 DAY,'10:00:00')),
        (@r3,@c3,5,NULL,'Labai rekomenduoju.',b'1',TIMESTAMP(@d - INTERVAL 4 DAY,'10:00:00')),
        (@r3,@e4,4,3,'Šuo stiprus, reikia geresnio pavadėlio.',b'1',TIMESTAMP(@d - INTERVAL 4 DAY,'12:00:00')),
        (@r4,@c1,4,NULL,'Viskas gerai.',b'1',TIMESTAMP(@d - INTERVAL 2 DAY,'10:00:00')),
        (@r5,@c4,3,NULL,'Galėtų būti daugiau informacijos.',b'1',TIMESTAMP(@d - INTERVAL 1 DAY,'10:00:00')),
        (@r6,@c2,1,NULL,'Netinkamas komentaras, paslėptas administratoriaus.',b'0',TIMESTAMP(@d - INTERVAL 19 DAY,'10:00:00'));

    -- Vieši komentarai su atsakymais (rekursinis medis)
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co1,@c2,NULL,'Ar kerpate ir didelius šunis?',TIMESTAMP(@d - INTERVAL 6 DAY,'10:00:00'),b'0',b'0');
    SET @k1 = LAST_INSERT_ID();
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co1,@m1,@k1,'Taip, kerpame visų dydžių šunis.',TIMESTAMP(@d - INTERVAL 6 DAY,'11:00:00'),b'0',b'0');
    SET @k2 = LAST_INSERT_ID();
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co1,@c2,@k2,'Ačiū! O kiek kainuotų labradoro kirpimas?',TIMESTAMP(@d - INTERVAL 6 DAY,'12:00:00'),b'1',b'0');
    SET @k3 = LAST_INSERT_ID();
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co1,@e1,@k3,'Kaina ta pati - 35 €.',TIMESTAMP(@d - INTERVAL 6 DAY,'13:00:00'),b'0',b'0');
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co1,@c4,NULL,'Reklama: pigūs pavadėliai...',TIMESTAMP(@d - INTERVAL 5 DAY,'10:00:00'),b'0',b'1');
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co1,@c1,@k1,'Mūsų bigliui irgi labai patiko.',TIMESTAMP(@d - INTERVAL 4 DAY,'10:00:00'),b'0',b'0');
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co3,@c3,NULL,'Ar vedžiojate ir savaitgaliais?',TIMESTAMP(@d - INTERVAL 3 DAY,'10:00:00'),b'0',b'0');
    SET @k7 = LAST_INSERT_ID();
    INSERT INTO comments (company_id,author_id,parent_id,comment_text,date_created,is_edited,is_removed) VALUES
        (@co3,@e4,@k7,'Taip, kasdien nuo 9 iki 18 val.',TIMESTAMP(@d - INTERVAL 3 DAY,'11:00:00'),b'0',b'0');
    COMMIT;
END //
DELIMITER ;
CALL kursinis_insert_demo();
DROP PROCEDURE kursinis_insert_demo;
