import cors from "cors";
import express from "express";
import { apiRouter } from "./api/routes.js";
import { config } from "./config.js";

const app = express();

app.use(cors());
app.use(express.json({ limit: "5mb" }));

// Mount API routes
app.use("/api/v1", apiRouter);

// Root health probe
app.get("/health", (_req, res) => {
  res.redirect("/api/v1/health");
});

// Root health probe
app.get("/", (_req, res) => {
  res.json({
    name: "ASTRA Solana Trading Service",
    version: "1.0.0",
    docs: "/api/v1/health",
  });
});

if (process.env.NODE_ENV !== "test") {
  app.listen(config.port, () => {
    console.log(`[ASTRA] Solana Trading Service running on port ${config.port}`);
  });
}

export default app;

