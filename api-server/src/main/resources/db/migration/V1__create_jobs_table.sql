-- Create the table that stores scheduled and executed jobs.
CREATE TABLE jobs (
    id UUID PRIMARY KEY, -- Unique identifier for each job.
    name TEXT NOT NULL, -- Human-readable job name.
    type TEXT NOT NULL, -- Job type used to select its handler.
    payload JSONB, -- Optional structured input for the job.
    status TEXT NOT NULL DEFAULT 'PENDING', -- Current job status.
    priority INT NOT NULL DEFAULT 5, -- Scheduling priority.
    scheduled_at TIMESTAMPTZ, -- Optional time when the job becomes eligible to run.
    deadline_at TIMESTAMPTZ, -- Optional time by which the job should finish.
    attempts INT NOT NULL DEFAULT 0, -- Number of execution attempts so far.
    max_attempts INT NOT NULL DEFAULT 3, -- Maximum allowed execution attempts.
    last_error TEXT, -- Details of the most recent execution failure.
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), -- Time when the job was created.
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now() -- Time when the job was last updated.
);
