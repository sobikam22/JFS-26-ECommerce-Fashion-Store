// DELIBERATELY WEAK sample for review. Do not use.
app.use(cors({ origin: '*', allowedHeaders: '*' }));
const SECRET = 'secret123';
const token = jwt.sign({ user, password: user.password, role: req.body.role }, SECRET);
const claims = jwt.decode(req.headers.authorization);
app.get('/api/admin/users', (req, res) => res.json(users));
app.post('/auth/login', login);
app.use((err, req, res, next) => res.status(500).send(err.stack));
app.listen(80);
