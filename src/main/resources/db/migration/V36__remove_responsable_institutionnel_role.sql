-- Preserve any permissions and user assignments before removing the temporary role.
INSERT INTO roles_permissions (role_id, permission_id)
SELECT public_agent.id, rp.permission_id
FROM roles responsable
JOIN roles_permissions rp ON rp.role_id = responsable.id
JOIN roles public_agent ON public_agent.code = 'PUBLIC_AGENT'
WHERE responsable.code = 'RESPONSABLE_INSTITUTIONNEL'
  AND NOT EXISTS (
      SELECT 1 FROM roles_permissions existing
      WHERE existing.role_id = public_agent.id AND existing.permission_id = rp.permission_id
  );

DELETE FROM utilisateurs_roles responsable_user
USING roles responsable, roles public_agent, utilisateurs_roles public_agent_user
WHERE responsable_user.role_id = responsable.id
  AND responsable.code = 'RESPONSABLE_INSTITUTIONNEL'
  AND public_agent.code = 'PUBLIC_AGENT'
  AND public_agent_user.utilisateur_id = responsable_user.utilisateur_id
  AND public_agent_user.role_id = public_agent.id;

UPDATE utilisateurs_roles user_role
SET role_id = public_agent.id
FROM roles responsable, roles public_agent
WHERE user_role.role_id = responsable.id
  AND responsable.code = 'RESPONSABLE_INSTITUTIONNEL'
  AND public_agent.code = 'PUBLIC_AGENT';

DELETE FROM roles_permissions
WHERE role_id IN (SELECT id FROM roles WHERE code = 'RESPONSABLE_INSTITUTIONNEL');
DELETE FROM roles WHERE code = 'RESPONSABLE_INSTITUTIONNEL';

ALTER TABLE roles DROP CONSTRAINT IF EXISTS roles_code_check;
ALTER TABLE roles ADD CONSTRAINT roles_code_check
    CHECK (code IN ('SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT', 'ENTREPRISE', 'CITOYEN'));
