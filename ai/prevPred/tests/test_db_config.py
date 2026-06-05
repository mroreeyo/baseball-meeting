import unittest

from ai.common.db_config import MissingDatabaseConfigError, load_database_config


class DatabaseConfigTest(unittest.TestCase):
    def test_missing_required_env_raises_clear_error(self):
        with self.assertRaises(MissingDatabaseConfigError) as context:
            load_database_config({})

        self.assertIn("DB_HOST", str(context.exception))
        self.assertIn("DB_PASSWORD", str(context.exception))

    def test_builds_sqlalchemy_url_from_env_without_default_uri_fallback(self):
        config = load_database_config(
            {
                "DB_HOST": "localhost",
                "DB_PORT": "3307",
                "DB_NAME": "dugout",
                "DB_USER": "ai_user",
                "DB_PASSWORD": "secret password",
            }
        )

        self.assertEqual(config.port, 3307)
        self.assertIn("mysql+pymysql://ai_user:secret+password@localhost:3307/dugout", config.sqlalchemy_url())
        self.assertEqual(config.redacted()["password"], "***")
