-- Weapons get alternative names, like jobs (job_alt_names).
CREATE TABLE public.weapon_alt_names (
    weapon_id bigint NOT NULL REFERENCES public.weapon(id) ON DELETE CASCADE,
    alt_names character varying(255)
);

CREATE INDEX idx_weapon_alt_names_weapon_id ON public.weapon_alt_names (weapon_id);

-- Allow descriptions longer than 255 characters (like File.description, Citizenship.entryText and the notes of BaseEntity).
ALTER TABLE public.weapon ALTER COLUMN description TYPE text;
