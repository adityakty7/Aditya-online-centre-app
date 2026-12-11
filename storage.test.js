const assert = require("node:assert/strict");
const { getBytes } = require("firebase/storage");
const { initializeTestEnvironment, assertFails, assertSucceeds } = require("@firebase/rules-unit-testing");
const { readFileSync } = require("node:fs");
const { test } = require("node:test");

test("Private file bytes are available only to their owner and an authorized admin", async () => {
  const [host, port] = (process.env.FIREBASE_STORAGE_EMULATOR_HOST || "127.0.0.1:9199").split(":");
  const env = await initializeTestEnvironment({
    projectId: "demo-no-project",
    storage: { host, port: Number(port), rules: readFileSync("storage.rules", "utf8") },
  });
  const bucket = "gs://demo-no-project.appspot.com";
  const ref = (context) => context.storage(bucket).ref("private_customer_documents/alice/doc1/dummy.pdf");
  try {
    await env.clearStorage();
    const owner = ref(env.authenticatedContext("alice"));
    const other = ref(env.authenticatedContext("bob"));
    const approved = ref(env.authenticatedContext("admin", {
      email: "adityakty77@gmail.com", email_verified: true,
    }));
    const unverified = ref(env.authenticatedContext("pretend-admin", {
      email: "adityakty77@gmail.com", email_verified: false,
    }));
    await assert.rejects(owner.getMetadata(), { code: "storage/object-not-found" });
    await assertFails(other.putString("dummy", "raw", { contentType: "application/pdf" }));
    await assertFails(owner.putString("dummy", "raw", { contentType: "text/plain" }));
    await assert.rejects(owner.getMetadata(), { code: "storage/object-not-found" });
    await assertSucceeds(owner.putString("%PDF-dummy", "raw", { contentType: "application/pdf" }));
    await assertSucceeds(owner.getMetadata());
    const bytes = await assertSucceeds(getBytes(approved._delegate));
    assert.equal(Buffer.from(bytes).toString(), "%PDF-dummy");
    await assertFails(other.getMetadata());
    await assertFails(unverified.getMetadata());
    await assertFails(ref(env.unauthenticatedContext()).getMetadata());
  } finally {
    await env.cleanup();
  }
});

test("Private delivery PDFs can be uploaded by an authorized admin and read by the order owner", async () => {
  const [host, port] = (process.env.FIREBASE_STORAGE_EMULATOR_HOST || "127.0.0.1:9199").split(":");
  const env = await initializeTestEnvironment({
    projectId: "demo-no-project",
    storage: { host, port: Number(port), rules: readFileSync("storage.rules", "utf8") },
  });
  const bucket = "gs://demo-no-project.appspot.com";
  const reference = context => context.storage(bucket).ref(
    "order_deliveries/alice/ord_demo/01234567-0123-0123-0123-0123456789ab.pdf"
  );
  try {
    const owner = reference(env.authenticatedContext("alice"));
    const other = reference(env.authenticatedContext("bob"));
    const admin = reference(env.authenticatedContext("admin", {
      email: "adityakty77@gmail.com", email_verified: true,
    }));
    const guest = reference(env.unauthenticatedContext());
    await assertFails(owner.putString("%PDF-dummy", "raw", { contentType: "application/pdf" }));
    await assertFails(admin.putString("not a pdf", "raw", { contentType: "text/plain" }));
    await assertSucceeds(admin.putString("%PDF-delivery", "raw", { contentType: "application/pdf" }));
    assert.equal(Buffer.from(await assertSucceeds(getBytes(owner._delegate))).toString(), "%PDF-delivery");
    await assertFails(other.getMetadata());
    await assertFails(guest.getMetadata());
    await assertFails(admin.putString("%PDF-replacement", "raw", { contentType: "application/pdf" }));
  } finally {
    await env.cleanup();
  }
});
