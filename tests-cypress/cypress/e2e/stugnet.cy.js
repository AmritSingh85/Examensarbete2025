const measurements = [];

const scenarios = {
  announce: "Annonsera",
  wanted: "Efterlysningar",
  wantedQuery: "Efterlysningar ?landskapsid=16",
  wantedLink: "Efterlysningar anchor Småland",
  searchResult: "Enkel sökning resultat",
};

function recordResult(name, start) {
  const elapsed = Math.round(performance.now() - start);
  measurements.push({ scenario: name, durationMs: elapsed });
  cy.log(`Cypress ticker (${name}): ${elapsed} ms`);
}

describe("Stugnet performance suite", () => {
  after(() => {
    cy.task("logTable", {
      title: "Cypress performance summary",
      rows: measurements,
    });
  });

  it("navigates to annonsera", () => {
    const start = performance.now();
    cy.visit("/annonsera.asp");
    cy.url().should("include", "annonsera.asp");
    cy.then(() => recordResult(scenarios.announce, start));
  });

  it("navigates to efterlysningar", () => {
    const start = performance.now();
    cy.visit("/oenskas_hyra.asp");
    cy.url().should("include", "oenskas_hyra.asp");
    cy.then(() => recordResult(scenarios.wanted, start));
  });

  it("opens efterlysningar for Småland via query", () => {
    const start = performance.now();
    cy.visit("/oenskas_hyra.asp?landskapsid=16");
    cy.url().should("include", "landskapsid=16");
    cy.then(() => recordResult(scenarios.wantedQuery, start));
  });

  it("opens efterlysningar for Småland via anchor", () => {
    const start = performance.now();
    cy.visit("/oenskas_hyra.asp");
    cy.get("a.linkbluebold[href*='landskapsid=16']").first().click();
    cy.url().should("include", "landskapsid=16");
    cy.then(() => recordResult(scenarios.wantedLink, start));
  });

  it("submits enkel sökning and views results", () => {
    const start = performance.now();
    cy.visit("/");
    cy.get("form[name='searchform']").should("exist");
    cy.get("select[name='landskap']").select("16");
    cy.get("select[name='minbaddar']").select("1");
    cy.get("select[name='vecka']").select("18");
    cy.get("select[name='maxpris']").select("20000");
    cy.get("input[type='submit'][value='Sök']").click();
    cy.url().should("include", "resultat.asp");
    cy.then(() => recordResult(scenarios.searchResult, start));
  });
});

