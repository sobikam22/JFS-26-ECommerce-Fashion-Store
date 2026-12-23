# Quick API Review Checklist

1. Is the URL a plural noun, with no verbs?
2. Does the method match the semantics (safe, idempotent, replace vs. partial)?
3. Does the status code tell the truth?
4. Are secrets kept out of URLs?
5. Do list endpoints paginate and filter?
6. Are business-rule conflicts returned as `409` or `422` with a machine-readable error code?
