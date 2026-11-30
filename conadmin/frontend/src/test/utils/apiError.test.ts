import { ResponseError } from "@client-api"
import { describe, expect, it } from "vitest"
import { toApiError } from "../../utils/apiError"

describe("toApiError", () => {
  it("uses the detail from a Problem Details response", async () => {
    const error = new ResponseError(
      new Response(JSON.stringify({ detail: "Project could not be saved" }), {
        status: 400,
        headers: { "content-type": "application/problem+json" },
      })
    )

    await expect(toApiError(error)).resolves.toEqual(
      new Error("Project could not be saved")
    )
  })

  it("uses the title when a Problem Details response has no detail", async () => {
    const error = new ResponseError(
      new Response(JSON.stringify({ title: "Forbidden" }), {
        status: 403,
        headers: { "content-type": "application/problem+json" },
      })
    )

    await expect(toApiError(error)).resolves.toEqual(new Error("Forbidden"))
  })

  it("uses a plain-text error response", async () => {
    const error = new ResponseError(
      new Response("Service temporarily unavailable", {
        status: 503,
        headers: { "content-type": "text/plain" },
      })
    )

    await expect(toApiError(error)).resolves.toEqual(
      new Error("Service temporarily unavailable")
    )
  })

  it("falls back to the HTTP status for an empty response", async () => {
    const error = new ResponseError(
      new Response(null, { status: 403, statusText: "Forbidden" })
    )

    await expect(toApiError(error)).resolves.toEqual(
      new Error("Request failed (403 Forbidden)")
    )
  })

  it("falls back to the HTTP status for malformed JSON", async () => {
    const error = new ResponseError(
      new Response("not-json", {
        status: 500,
        statusText: "Internal Server Error",
        headers: { "content-type": "application/json" },
      })
    )

    await expect(toApiError(error)).resolves.toEqual(
      new Error("Request failed (500 Internal Server Error)")
    )
  })
})
