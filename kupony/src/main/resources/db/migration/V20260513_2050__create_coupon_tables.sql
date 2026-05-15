create table coupons (
    id uuid not null,
    code varchar(64) not null,
    code_normalized varchar(64) not null,
    created_at timestamp with time zone not null,
    max_usages integer not null,
    current_usages integer not null,
    country_code varchar(2) not null,
    constraint pk_coupons primary key (id),
    constraint uk_coupons_code_normalized unique (code_normalized),
    constraint chk_coupons_max_usages_positive check (max_usages > 0),
    constraint chk_coupons_current_usages_valid check (current_usages >= 0 and current_usages <= max_usages)
);

create table coupon_redemptions (
    id uuid not null,
    coupon_id uuid not null,
    user_id varchar(128) not null,
    redeemed_at timestamp with time zone not null,
    ip_address varchar(45) not null,
    country_code varchar(2) not null,
    constraint pk_coupon_redemptions primary key (id),
    constraint fk_coupon_redemptions_coupon foreign key (coupon_id) references coupons (id),
    constraint uk_coupon_redemptions_coupon_user unique (coupon_id, user_id)
);

create index idx_coupon_redemptions_coupon_id on coupon_redemptions (coupon_id);
