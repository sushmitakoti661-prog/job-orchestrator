-- Store an audit entry for each job status change.
CREATE TABLE job_history (
    id UUID PRIMARY KEY, -- Unique identifier for this history entry.
    job_id UUID NOT NULL REFERENCES jobs(id) ON DELETE CASCADE, -- Parent job; delete history with its job.
    from_status TEXT, -- Status before the change, null when the job is created.
    to_status TEXT NOT NULL, -- Status after the change.
    reason TEXT, -- Optional explanation for the status change.
    created_at TIMESTAMPTZ NOT NULL DEFAULT now() -- Time when the history entry was created.
);

-- Speed up history lookups by parent job.
CREATE INDEX idx_job_history_job_id ON job_history(job_id);
