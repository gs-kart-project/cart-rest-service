db = db.getSiblingDB(process.env.CART_MONGO_DATABASE);
db.createUser({
  user: process.env.CART_MONGO_USER,
  pwd: process.env.CART_MONGO_PASSWORD,
  roles: [{ role: "readWrite", db: process.env.CART_MONGO_DATABASE }],
});
