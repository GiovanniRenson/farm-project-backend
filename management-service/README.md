voici la structure de ma base de donnees pour mon services de management je ne pas s'il faudrais encore 
ajouter certaines informations
USER (id, username, email, phone, password, is_active, is_locked, created_at)

ROLE (id, name, description)

PERMISSION (id, name, description)

USER_ROLE (id, user_id, role_id, assigned_at)

ROLE_PERMISSION (id, role_id, permission_id)

REFRESH_TOKEN (id, token, user_id, expiry_date, revoked)

mais je voudrais utiliser le oauth2 