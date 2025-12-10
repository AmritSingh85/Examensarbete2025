const { defineConfig } = require("cypress");
const fs = require("fs");
const path = require("path");
const yaml = require("js-yaml");

const appConfigPath = path.resolve(
  __dirname,
  "src",
  "main",
  "resources",
  "application.yaml"
);

let targetUrl = "https://www.stugnet.se/";
try {
  const parsed = yaml.load(fs.readFileSync(appConfigPath, "utf8"));
  targetUrl = parsed?.app?.["target-url"] ?? targetUrl;
} catch (error) {
  console.warn("Falling back to default URL, could not read application.yaml", error);
}

function renderTable(title, rows = []) {
  if (!rows.length) {
    console.log(`\n${title}\n(no measurements)\n`);
    return;
  }
  const header = "+----+--------------------------------------+-----------+";
  console.log(`\n${title}`);
  console.log(header);
  console.log("| #  | Scenario                               | Duration  |");
  console.log(header);
  rows.forEach((row, index) => {
    const label = row.scenario ?? `Scenario ${index + 1}`;
    const duration = row.durationMs ?? "-";
    console.log(
      `| ${String(index + 1).padEnd(2)} | ${label.padEnd(38)} | ${String(duration).padEnd(9)} |`
    );
  });
  console.log(header);
}

module.exports = defineConfig({
  e2e: {
    baseUrl: targetUrl,
    supportFile: false,
    video: false,
    screenshotOnRunFailure: false,
    setupNodeEvents(on, config) {
      on("task", {
        logTable(payload) {
          renderTable(payload?.title ?? "Cypress measurements", payload?.rows ?? []);
          return null;
        },
      });
      return config;
    },
  },
});

