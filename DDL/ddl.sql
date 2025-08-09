create database customerdb

use customerdb

create table app_user
(
    password  varchar(255)                        null,
    roles     varchar(255)                        null,
    username  varchar(255)                        not null
        primary key,
    algorithm enum ('BCRYPT', 'PBKDF2', 'SCRYPT') null
);

create table customerdb.BATCH_JOB_EXECUTION
(
    JOB_EXECUTION_ID bigint        not null
        primary key,
    VERSION          bigint        null,
    JOB_INSTANCE_ID  bigint        not null,
    CREATE_TIME      datetime(6)   not null,
    START_TIME       datetime(6)   null,
    END_TIME         datetime(6)   null,
    STATUS           varchar(10)   null,
    EXIT_CODE        varchar(2500) null,
    EXIT_MESSAGE     varchar(2500) null,
    LAST_UPDATED     datetime(6)   null,
    constraint JOB_INST_EXEC_FK
        foreign key (JOB_INSTANCE_ID) references customerdb.BATCH_JOB_INSTANCE (JOB_INSTANCE_ID)
);

create table customerdb.BATCH_JOB_EXECUTION_CONTEXT
(
    JOB_EXECUTION_ID   bigint        not null
        primary key,
    SHORT_CONTEXT      varchar(2500) not null,
    SERIALIZED_CONTEXT text          null,
    constraint JOB_EXEC_CTX_FK
        foreign key (JOB_EXECUTION_ID) references customerdb.BATCH_JOB_EXECUTION (JOB_EXECUTION_ID)
);

create table customerdb.BATCH_JOB_EXECUTION_PARAMS
(
    JOB_EXECUTION_ID bigint        not null,
    PARAMETER_NAME   varchar(100)  not null,
    PARAMETER_TYPE   varchar(100)  not null,
    PARAMETER_VALUE  varchar(2500) null,
    IDENTIFYING      char          not null,
    constraint JOB_EXEC_PARAMS_FK
        foreign key (JOB_EXECUTION_ID) references customerdb.BATCH_JOB_EXECUTION (JOB_EXECUTION_ID)
);

create table customerdb.BATCH_JOB_EXECUTION_SEQ
(
    ID         bigint not null,
    UNIQUE_KEY char   not null,
    constraint UNIQUE_KEY_UN
        unique (UNIQUE_KEY)
);

create table customerdb.BATCH_JOB_INSTANCE
(
    JOB_INSTANCE_ID bigint       not null
        primary key,
    VERSION         bigint       null,
    JOB_NAME        varchar(100) not null,
    JOB_KEY         varchar(32)  not null,
    constraint JOB_INST_UN
        unique (JOB_NAME, JOB_KEY)
);

create table customerdb.BATCH_JOB_SEQ
(
    ID         bigint not null,
    UNIQUE_KEY char   not null,
    constraint UNIQUE_KEY_UN
        unique (UNIQUE_KEY)
);

create table customerdb.BATCH_STEP_EXECUTION
(
    STEP_EXECUTION_ID  bigint        not null
        primary key,
    VERSION            bigint        not null,
    STEP_NAME          varchar(100)  not null,
    JOB_EXECUTION_ID   bigint        not null,
    CREATE_TIME        datetime(6)   not null,
    START_TIME         datetime(6)   null,
    END_TIME           datetime(6)   null,
    STATUS             varchar(10)   null,
    COMMIT_COUNT       bigint        null,
    READ_COUNT         bigint        null,
    FILTER_COUNT       bigint        null,
    WRITE_COUNT        bigint        null,
    READ_SKIP_COUNT    bigint        null,
    WRITE_SKIP_COUNT   bigint        null,
    PROCESS_SKIP_COUNT bigint        null,
    ROLLBACK_COUNT     bigint        null,
    EXIT_CODE          varchar(2500) null,
    EXIT_MESSAGE       varchar(2500) null,
    LAST_UPDATED       datetime(6)   null,
    constraint JOB_EXEC_STEP_FK
        foreign key (JOB_EXECUTION_ID) references customerdb.BATCH_JOB_EXECUTION (JOB_EXECUTION_ID)
);

create table customerdb.BATCH_STEP_EXECUTION_CONTEXT
(
    STEP_EXECUTION_ID  bigint        not null
        primary key,
    SHORT_CONTEXT      varchar(2500) not null,
    SERIALIZED_CONTEXT text          null,
    constraint STEP_EXEC_CTX_FK
        foreign key (STEP_EXECUTION_ID) references customerdb.BATCH_STEP_EXECUTION (STEP_EXECUTION_ID)
);

create table customerdb.BATCH_STEP_EXECUTION_SEQ
(
    ID         bigint not null,
    UNIQUE_KEY char   not null,
    constraint UNIQUE_KEY_UN
        unique (UNIQUE_KEY)
);

create table customerdb.customer
(
    id         bigint auto_increment
        primary key,
    name       varchar(100)                        not null,
    email      varchar(100)                        not null,
    phone      varchar(20)                         null,
    country    varchar(50)                         null,
    created_at timestamp default CURRENT_TIMESTAMP null,
    constraint email
        unique (email)
);

INSERT INTO customerdb.customer (name, email, phone, country) VALUES
('John Doe', 'john.doe@example.com', '123-456-7890', 'USA'),
('Jane Smith', 'jane.smith@example.com', '234-567-8901', 'Canada'),
('Bob Johnson', 'bob.johnson@example.com', '345-678-9012', 'UK'),
('Alice Williams', 'alice.williams@example.com', '456-789-0123', 'Australia'),
('Charlie Brown', 'charlie.brown@example.com', '567-890-1234', 'Germany'),
('David Lee', 'david.lee@example.com', '678-901-2345', 'India'),
('Eva Davis', 'eva.davis@example.com', '789-012-3456', 'France'),
('Frank Clark', 'frank.clark@example.com', '890-123-4567', 'Spain'),
('Grace Harris', 'grace.harris@example.com', '901-234-5678', 'Italy'),
('Henry Walker', 'henry.walker@example.com', '012-345-6789', 'Brazil');


