ALTER TABLE pictures
ADD COLUMN path_sm VARCHAR(255),
ADD COLUMN path_md VARCHAR(255);

UPDATE pictures
SET path_sm = regexp_replace(path, '(\.[^./]+)$', '-sm\1'),
    path_md = regexp_replace(path, '(\.[^./]+)$', '-md\1');

ALTER TABLE pictures
ALTER COLUMN path_sm SET NOT NULL,
ALTER COLUMN path_md SET NOT NULL;
