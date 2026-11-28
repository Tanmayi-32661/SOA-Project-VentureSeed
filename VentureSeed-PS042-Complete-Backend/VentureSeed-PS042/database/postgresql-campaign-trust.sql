-- Non-destructive PostgreSQL schema additions for Campaign Service.
-- Existing campaigns are backfilled as UNVERIFIED; no existing rows are removed.
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verification_status varchar(30) NOT NULL DEFAULT 'UNVERIFIED';
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verification_reviewer_id bigint;
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verification_reviewed_at timestamp;
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verification_reason varchar(255);
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS fraud_confirmed boolean NOT NULL DEFAULT false;
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS fraud_confirmed_by bigint;
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS fraud_confirmed_at timestamp;
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS fraud_evidence varchar(3000);
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verified_title varchar(255);
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verified_description text;
ALTER TABLE campaigns ADD COLUMN IF NOT EXISTS verified_target_amount double precision;

CREATE TABLE IF NOT EXISTS campaign_evidence (
 id bigserial PRIMARY KEY, campaign_id bigint NOT NULL, submitted_by bigint NOT NULL,
 category varchar(255) NOT NULL, description varchar(2000), reference_url varchar(2000),
 confidential boolean NOT NULL DEFAULT true, submitted_at timestamp NOT NULL DEFAULT current_timestamp,
 review_status varchar(255) NOT NULL DEFAULT 'SUBMITTED', reviewed_by bigint, reviewed_at timestamp, review_note varchar(2000)
);
CREATE TABLE IF NOT EXISTS campaign_verification_history (
 id bigserial PRIMARY KEY, campaign_id bigint NOT NULL, status varchar(255) NOT NULL,
 reviewer_id bigint, reason varchar(2000), created_at timestamp NOT NULL DEFAULT current_timestamp
);
CREATE TABLE IF NOT EXISTS campaign_reports (
 id bigserial PRIMARY KEY, campaign_id bigint NOT NULL, reporter_id bigint NOT NULL,
 reason varchar(255) NOT NULL, details varchar(3000), status varchar(255) NOT NULL DEFAULT 'OPEN',
 moderator_id bigint, moderated_at timestamp, moderation_reason varchar(2000), created_at timestamp NOT NULL DEFAULT current_timestamp
);
CREATE TABLE IF NOT EXISTS campaign_updates (
 id bigserial PRIMARY KEY, campaign_id bigint NOT NULL, created_by bigint NOT NULL,
 title varchar(200) NOT NULL, message varchar(3000) NOT NULL, evidence_summary varchar(1000), created_at timestamp NOT NULL DEFAULT current_timestamp
);

CREATE INDEX IF NOT EXISTS idx_campaign_evidence_campaign ON campaign_evidence(campaign_id);
CREATE INDEX IF NOT EXISTS idx_campaign_verification_history_campaign ON campaign_verification_history(campaign_id);
CREATE INDEX IF NOT EXISTS idx_campaign_reports_status ON campaign_reports(status);
CREATE INDEX IF NOT EXISTS idx_campaign_updates_campaign ON campaign_updates(campaign_id);
