ALTER TABLE brands DROP COLUMN picture_id;

DELETE FROM pictures WHERE path LIKE '/app/uploads/defaults/brands/%';