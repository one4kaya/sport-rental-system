alter table bookings add column created_at timestamp;

update bookings
set created_at = desired_start_at
where created_at is null;

alter table bookings alter column created_at set not null;
alter table bookings add column issued_at timestamp;

alter table bookings add constraint chk_booking_issue_time
    check (issued_at is null or issued_at >= created_at);
