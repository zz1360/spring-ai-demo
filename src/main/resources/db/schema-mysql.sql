create table if not exists report_generation_requests (
    id varchar(36) primary key,
    status varchar(32) not null,
    diagnosis_object_type varchar(64) not null,
    diagnosis_object_id varchar(64) not null,
    diagnosis_object_name varchar(128),
    attribution_object_type varchar(64) not null,
    attribution_object_ids varchar(512),
    start_date date not null,
    end_date date not null,
    report_id varchar(36),
    file_name varchar(255),
    preview_url varchar(255),
    download_url varchar(255),
    created_at timestamp not null,
    updated_at timestamp not null,
    error_message varchar(1000),
    index idx_report_generation_requests_status (status, created_at)
);

create table if not exists report_parameter_options (
    id bigint auto_increment primary key,
    parameter_code varchar(64) not null,
    parameter_name varchar(128) not null,
    option_value varchar(64) not null,
    option_label varchar(128) not null,
    option_description varchar(255),
    sort_order int not null,
    default_option boolean not null,
    enabled boolean not null,
    unique key uq_report_parameter_option (parameter_code, option_value)
);

create table if not exists report_request_parameters (
    request_id varchar(36) not null,
    parameter_code varchar(64) not null,
    option_value varchar(64) not null,
    primary key (request_id, parameter_code),
    index idx_report_request_parameters_request (request_id)
);

create table if not exists diagnosis_object_options (
    id bigint auto_increment primary key,
    object_type varchar(64) not null,
    object_id varchar(64) not null,
    object_name varchar(128) not null,
    sort_order int not null,
    enabled boolean not null,
    unique key uq_diagnosis_object_option (object_type, object_id)
);

create table if not exists attribution_object_type_options (
    id bigint auto_increment primary key,
    object_type varchar(64) not null,
    type_name varchar(128) not null,
    sort_order int not null,
    enabled boolean not null,
    unique key uq_attribution_object_type_option (object_type)
);

create table if not exists attribution_object_options (
    id bigint auto_increment primary key,
    object_type varchar(64) not null,
    object_id varchar(64) not null,
    object_name varchar(128) not null,
    sort_order int not null,
    enabled boolean not null,
    unique key uq_attribution_object_option (object_type, object_id),
    index idx_attribution_object_options_type (object_type, enabled, sort_order)
);

create table if not exists diagnosis_metrics (
    id bigint auto_increment primary key,
    diagnosis_object_type varchar(64) not null,
    diagnosis_object_id varchar(64) not null,
    diagnosis_object_name varchar(128) not null,
    attribution_object_type varchar(64) not null,
    attribution_object_id varchar(64) not null,
    attribution_object_name varchar(128) not null,
    metric_date date not null,
    metric_name varchar(64) not null,
    metric_direction varchar(32) not null,
    actual_value decimal(14, 4) not null,
    baseline_value decimal(14, 4) not null,
    unit varchar(32) not null,
    index idx_diagnosis_metrics_lookup (
        diagnosis_object_type,
        diagnosis_object_id,
        attribution_object_type,
        attribution_object_id,
        metric_date
    )
);
