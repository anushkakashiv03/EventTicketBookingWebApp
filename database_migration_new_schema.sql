-- ========================================
-- DATABASE MIGRATION SCRIPT
-- Event Ticket Booking System - New Schema
-- ========================================
-- This script adds new columns to existing tables
-- Run this BEFORE starting the updated application
-- ========================================

USE MovieTicketBooking;

-- ========================================
-- STEP 1: Update Shows Table
-- ========================================
-- Add new seat management columns
ALTER TABLE shows 
ADD COLUMN IF NOT EXISTS ticket_price DOUBLE DEFAULT 0 AFTER image_url,
ADD COLUMN IF NOT EXISTS total_seats INT DEFAULT 0 AFTER ticket_price,
ADD COLUMN IF NOT EXISTS booked_seats INT DEFAULT 0 AFTER total_seats;

-- ========================================
-- STEP 2: Update Booking Table  
-- ========================================
-- Add new payment and booking columns
ALTER TABLE booking
ADD COLUMN IF NOT EXISTS show_id BIGINT AFTER show_name,
ADD COLUMN IF NOT EXISTS number_of_tickets INT DEFAULT 1 AFTER show_id,
ADD COLUMN IF NOT EXISTS ticket_price DOUBLE DEFAULT 0 AFTER number_of_tickets,
ADD COLUMN IF NOT EXISTS total_amount DOUBLE DEFAULT 0 AFTER ticket_price,
ADD COLUMN IF NOT EXISTS payment_status VARCHAR(50) DEFAULT 'PENDING' AFTER booking_status,
ADD COLUMN IF NOT EXISTS payment_mode VARCHAR(100) DEFAULT 'Demo Payment' AFTER payment_status,
ADD COLUMN IF NOT EXISTS payment_date DATETIME AFTER payment_mode;

-- ========================================
-- STEP 3: Migrate Existing Data (Optional)
-- ========================================
-- Update existing shows with default values
UPDATE shows 
SET ticket_price = COALESCE(platinum_price, gold_price, silver_price, 1000),
    total_seats = COALESCE(platinum_seats + gold_seats + silver_seats, 100),
    booked_seats = 0
WHERE ticket_price IS NULL OR ticket_price = 0;

-- Update existing bookings with default values
UPDATE booking 
SET payment_status = 'SUCCESS',
    payment_mode = 'Demo Payment',
    number_of_tickets = COALESCE(ticket_count, 1),
    total_amount = COALESCE(total_price, 1000)
WHERE payment_status IS NULL OR payment_status = '';

-- ========================================
-- STEP 4: Add Sample Events with New Schema
-- ========================================
-- Clear old sample data (optional - comment out if you want to keep existing data)
-- DELETE FROM shows WHERE show_name LIKE 'Rock Concert%' OR show_name LIKE 'Comedy%';

-- Insert new events with proper seat management
INSERT INTO shows (show_name, show_desc, venue, date, time, category, image_url, ticket_price, total_seats, booked_seats)
VALUES 
('Bollywood Night 2026', 'Live performances by top Bollywood singers', 'Grand Arena', '2026-08-18', '19:00', 'Concert', 
 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=400', 1500, 500, 0),
 
('Stand Up Comedy Special', 'Hilarious evening with famous comedians', 'Comedy Club Central', '2026-08-22', '20:30', 'Comedy',
 'https://images.unsplash.com/photo-1585699324551-f6c309eedeca?w=400', 800, 200, 0),
 
('Football Championship', 'City Derby Match - Finals', 'City Sports Stadium', '2026-08-28', '18:00', 'Sports',
 'https://images.unsplash.com/photo-1522778119026-d647f0596c20?w=400', 2000, 1000, 0),
 
('Classical Music Evening', 'Symphony orchestra live performance', 'Royal Theatre', '2026-09-05', '19:30', 'Concert',
 'https://images.unsplash.com/photo-1507838153414-b4b713384a76?w=400', 1200, 300, 0),
 
('Broadway Musical', 'Award-winning musical performance', 'Broadway Theater', '2026-09-12', '20:00', 'Theater',
 'https://images.unsplash.com/photo-1503095396549-807759245b35?w=400', 2500, 400, 0);

-- ========================================
-- STEP 5: Verification Queries
-- ========================================
SELECT 'Migration completed successfully!' AS Status;

-- Check shows table structure
DESCRIBE shows;

-- Check booking table structure
DESCRIBE booking;

-- Verify data
SELECT show_name, ticket_price, total_seats, booked_seats, (total_seats - booked_seats) as available_seats FROM shows;

SELECT booking_id, show_name, number_of_tickets, total_amount, booking_status, payment_status FROM booking LIMIT 10;

-- ========================================
-- NOTES:
-- ========================================
-- 1. Backup your database before running this migration
-- 2. Run this script ONCE before starting the updated application
-- 3. Old platinum/gold/silver columns are kept for backward compatibility
-- 4. New bookings will use totalSeats, bookedSeats, availableSeats system
-- ========================================
