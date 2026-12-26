-- Standardize enum values

ALTER TYPE user_role RENAME VALUE 'User' TO 'USER';
ALTER TYPE user_role RENAME VALUE 'Manager' TO 'MANAGER';
ALTER TYPE user_role RENAME VALUE 'Admin' TO 'ADMIN';

ALTER TYPE account_status RENAME VALUE 'Active' TO 'ACTIVE';
ALTER TYPE account_status RENAME VALUE 'Blocked' TO 'BLOCKED';

ALTER TYPE item_type RENAME VALUE 'Product' TO 'PRODUCT';
ALTER TYPE item_type RENAME VALUE 'Dish' TO 'DISH';

ALTER TYPE item_visibility RENAME VALUE 'Public' TO 'PUBLIC';
ALTER TYPE item_visibility RENAME VALUE 'Private' TO 'PRIVATE';

ALTER TYPE creation_type RENAME VALUE 'Manual' TO 'MANUAL';
ALTER TYPE creation_type RENAME VALUE 'FromIngredients' TO 'FROM_INGREDIENTS';

ALTER TYPE meal_type RENAME VALUE 'Breakfast' TO 'BREAKFAST';
ALTER TYPE meal_type RENAME VALUE 'Lunch' TO 'LUNCH';
ALTER TYPE meal_type RENAME VALUE 'Dinner' TO 'DINNER';
ALTER TYPE meal_type RENAME VALUE 'Snack' TO 'SNACK';

ALTER TYPE calculation_method RENAME VALUE 'Manual' TO 'MANUAL';
ALTER TYPE calculation_method RENAME VALUE 'Automatic' TO 'AUTOMATIC';

ALTER TYPE sex_type RENAME VALUE 'Male' TO 'MALE';
ALTER TYPE sex_type RENAME VALUE 'Female' TO 'FEMALE';
ALTER TYPE sex_type RENAME VALUE 'Other' TO 'OTHER';

ALTER TYPE publication_status RENAME VALUE 'NotSubmitted' TO 'NOT_SUBMITTED';
ALTER TYPE publication_status RENAME VALUE 'Pending' TO 'PENDING';
ALTER TYPE publication_status RENAME VALUE 'Approved' TO 'APPROVED';
ALTER TYPE publication_status RENAME VALUE 'Rejected' TO 'REJECTED';

ALTER TYPE request_status RENAME VALUE 'Pending' TO 'PENDING';
ALTER TYPE request_status RENAME VALUE 'Approved' TO 'APPROVED';
ALTER TYPE request_status RENAME VALUE 'Rejected' TO 'REJECTED';

ALTER TYPE invitation_status RENAME VALUE 'Active' TO 'ACTIVE';
ALTER TYPE invitation_status RENAME VALUE 'Used' TO 'USED';
ALTER TYPE invitation_status RENAME VALUE 'Expired' TO 'EXPIRED';
ALTER TYPE invitation_status RENAME VALUE 'Revoked' TO 'REVOKED';

-- Convert calendar dates to UTC timestamps

ALTER TABLE food_diary
    ALTER COLUMN date TYPE TIMESTAMPTZ
    USING (date::timestamp AT TIME ZONE 'UTC');

ALTER TABLE nutrition_goal
    ALTER COLUMN start_date TYPE TIMESTAMPTZ
    USING (start_date::timestamp AT TIME ZONE 'UTC'),
    ALTER COLUMN end_date TYPE TIMESTAMPTZ
    USING (end_date::timestamp AT TIME ZONE 'UTC');

-- Preserve calendar-day semantics

ALTER TABLE food_diary
    ADD CONSTRAINT chk_food_diary_utc_midnight
    CHECK ((date AT TIME ZONE 'UTC')::time = TIME '00:00:00');

ALTER TABLE nutrition_goal
    ADD CONSTRAINT chk_nutrition_goal_utc_midnight
    CHECK (
        (start_date AT TIME ZONE 'UTC')::time = TIME '00:00:00'
        AND (
            end_date IS NULL
            OR (end_date AT TIME ZONE 'UTC')::time = TIME '00:00:00'
        )
    );