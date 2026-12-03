-- Run once on existing PostgreSQL databases to allow full paper metadata.
ALTER TABLE research_paper
    ALTER COLUMN title TYPE TEXT USING title::text,
    ALTER COLUMN abstract_text TYPE TEXT USING abstract_text::text,
    ALTER COLUMN methodology_summary TYPE TEXT USING methodology_summary::text,
    ALTER COLUMN source_link TYPE TEXT USING source_link::text;
