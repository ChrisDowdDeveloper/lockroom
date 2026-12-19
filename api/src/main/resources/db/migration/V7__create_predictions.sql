-- V7: predictions (Architecture p. 13)
CREATE TABLE model_prediction (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    market_id uuid NOT NULL,
    outcome_id uuid NOT NULL,
    reference_line numeric(12,4),
    reference_book_id uuid,
    reference_price integer,
    model_version text NOT NULL,
    run_key text NOT NULL,
    input_fingerprint text NOT NULL,
    input_data_as_of timestamptz NOT NULL,
    predicted_at timestamptz NOT NULL,
    win_probability numeric(9,8) NOT NULL,
    push_probability numeric(9,8) NOT NULL,
    loss_probability numeric(9,8) NOT NULL,
    fair_line numeric(12,4),
    confidence numeric(9,8),
    explanation text,
    metadata jsonb NOT NULL,
    CONSTRAINT uq_model_prediction_run UNIQUE NULLS NOT DISTINCT
        (run_key, outcome_id, reference_line, reference_book_id),
    CONSTRAINT fk_model_prediction_outcome FOREIGN KEY (outcome_id, market_id)
        REFERENCES market_outcome (id, market_id) ON DELETE RESTRICT,
    CONSTRAINT fk_model_prediction_book FOREIGN KEY (reference_book_id)
        REFERENCES sportsbook (id) ON DELETE RESTRICT,
    CONSTRAINT ck_model_prediction_probabilities CHECK (
        win_probability BETWEEN 0 AND 1
        AND push_probability BETWEEN 0 AND 1
        AND loss_probability BETWEEN 0 AND 1
        AND (confidence IS NULL OR confidence BETWEEN 0 AND 1)
    ),
    -- Two units in the last decimal place allow independent rounding.
    CONSTRAINT ck_model_prediction_probability_sum CHECK (
        abs(win_probability + push_probability + loss_probability - 1) <= 0.00000002
    ),
    CONSTRAINT ck_model_prediction_reference_price CHECK (
        reference_price IS NULL OR reference_price <= -100 OR reference_price >= 100
    )
);
CREATE INDEX ix_model_prediction_outcome_market ON model_prediction (outcome_id, market_id);
CREATE INDEX ix_model_prediction_book ON model_prediction (reference_book_id);
CREATE INDEX ix_model_prediction_outcome_line_time
    ON model_prediction (outcome_id, reference_line, predicted_at DESC);
