UPDATE pictures
SET path = REPLACE(path, '/app/uploads/brands/defaults/', '/app/uploads/defaults/brands/')
WHERE path LIKE '/app/uploads/brands/defaults/%';