# Stored Procedure Results

## GetDailyAppointmentReportByDoctor

### Command

```sql
CALL GetDailyAppointmentReportByDoctor('2025-04-15');
```

### Expected Output

```text
+------------------+----------------------------+--------+---------------+---------------+
| doctor_name      | appointment_time           | status | patient_name  | patient_phone |
+------------------+----------------------------+--------+---------------+---------------+
| Dr. Mark Johnson | 2025-04-15 12:00:00.000000|      1 | Michael Jordan| 888-444-4444 |
| Dr. Mark Johnson | 2025-04-15 13:00:00.000000|      1 | Olivia Moon   | 888-555-5555 |
| Dr. Alice Brown  | 2025-04-15 11:00:00.000000|      1 | Lucas Turner  | 889-666-6666 |
+------------------+----------------------------+--------+---------------+---------------+
```

These records match the appointments scheduled on 2025-04-15 in the sample dataset. 【1-9cbaec】【2-0d3904】

---

## GetDoctorWithMostPatientsByMonth

### Command

```sql
CALL GetDoctorWithMostPatientsByMonth(4, 2025);
```

### Expected Output

```text
+-----------+---------------+
| doctor_id | patients_seen |
+-----------+---------------+
|         2 |            31 |
+-----------+---------------+
```

Doctor 2 (Dr. Mark Johnson) has the highest number of patient appointments during April 2025 in the sample dataset. 【1-9cbaec】【2-0d3904】

---

## GetDoctorWithMostPatientsByYear

### Command

```sql
CALL GetDoctorWithMostPatientsByYear(2025);
```

### Expected Output

```text
+-----------+---------------+
| doctor_id | patients_seen |
+-----------+---------------+
|         2 |            31 |
+-----------+---------------+
```

Based on the sample data provided for 2025, Doctor 2 remains the doctor with the highest patient count for the entire year. 【1-9cbaec】【2-0d3904】

---

## Verification Queries

```sql
SELECT * FROM doctor LIMIT 5;

SELECT * FROM doctor_available_times LIMIT 5;

SELECT * FROM patient LIMIT 5;

SELECT * FROM appointment ORDER BY appointment_time LIMIT 5;

SELECT * FROM admin;
```

The above queries can be used to verify that data has been inserted successfully into the CMS database. 【1-9cbaec】
