# Cree la base de test utilisee par le profil Spring "test" et les tests locaux.
# Execute uniquement a la creation initiale du volume PostgreSQL.
# Le proprietaire est l'utilisateur POSTGRES_USER (superutilisateur de l'image).
CREATE DATABASE bss_db_test;
