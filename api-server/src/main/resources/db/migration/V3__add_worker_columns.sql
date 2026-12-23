-- Add nullable worker assignment and execution-start metadata to jobs.
ALTER TABLE jobs
    ADD COLUMN worker_id TEXT, -- Worker currently assigned to the job.
    ADD COLUMN started_at TIMESTAMPTZ; -- Time when the current execution started.
