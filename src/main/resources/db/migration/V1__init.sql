create table courses (
    id uuid primary key,
    name varchar(160) not null,
    description text,
    created_at timestamp with time zone not null default now()
);

create table offerings (
    id uuid primary key,
    course_id uuid not null references courses(id),
    teacher_id uuid not null,
    title varchar(160) not null,
    teacher_timezone varchar(80) not null,
    capacity integer not null,
    booked_count integer not null default 0,
    created_at timestamp with time zone not null default now(),
    constraint chk_offering_capacity_positive check (capacity > 0),
    constraint chk_offering_booked_count check (booked_count >= 0 and booked_count <= capacity)
);

create index idx_offerings_teacher on offerings(teacher_id);

create table sessions (
    id uuid primary key,
    offering_id uuid not null references offerings(id) on delete cascade,
    teacher_id uuid not null,
    start_time timestamp with time zone not null,
    end_time timestamp with time zone not null,
    created_at timestamp with time zone not null default now(),
    constraint chk_session_time_order check (start_time < end_time)
);

create index idx_sessions_offering_start on sessions(offering_id, start_time);
create index idx_sessions_teacher_time on sessions(teacher_id, start_time, end_time);

create table bookings (
    id uuid primary key,
    parent_id uuid not null,
    offering_id uuid not null references offerings(id),
    booked_at timestamp with time zone not null default now(),
    constraint uq_booking_parent_offering unique(parent_id, offering_id)
);

create index idx_bookings_parent on bookings(parent_id);
create index idx_bookings_offering on bookings(offering_id);

create table parent_booking_guards (
    parent_id uuid primary key,
    created_at timestamp with time zone not null default now()
);

create table parent_session_locks (
    id uuid primary key,
    booking_id uuid not null references bookings(id) on delete cascade,
    parent_id uuid not null,
    session_id uuid not null references sessions(id),
    start_time timestamp with time zone not null,
    end_time timestamp with time zone not null,
    constraint uq_parent_session_lock unique(parent_id, session_id),
    constraint chk_lock_time_order check (start_time < end_time)
);

create index idx_parent_session_locks_parent_time
    on parent_session_locks(parent_id, start_time, end_time);
