import { ResponseError, type ProblemDetail } from "@client-api"

type ApiErrorBody = ProblemDetail & { message?: string }

export async function toApiError(error: ResponseError): Promise<Error> {
  const { response } = error
  const status = [response.status, response.statusText]
    .filter(Boolean)
    .join(" ")
  const fallbackMessage = `Request failed (${status || "unknown response"})`

  let responseText: string
  try {
    responseText = await response.text()
  } catch {
    return new Error(fallbackMessage)
  }

  if (!responseText.trim()) {
    return new Error(fallbackMessage)
  }

  try {
    const body = JSON.parse(responseText) as ApiErrorBody
    const message = body.detail ?? body.title ?? body.message
    if (message?.trim()) {
      return new Error(message)
    }
  } catch {
    if (response.headers.get("content-type")?.startsWith("text/plain")) {
      return new Error(responseText.trim())
    }
  }

  return new Error(fallbackMessage)
}
