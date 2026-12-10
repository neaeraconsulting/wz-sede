import { ReactNode, useMemo } from "react"
import {
  AuthSessionControllerApi,
  Configuration,
  ContactControllerApi,
  ContractorControllerApi,
  DelayControllerApi,
  FieldDeviceControllerApi,
  IpdProjectControllerApi,
  NotificationHistoryControllerApi,
  ProjectControllerApi,
  RoadEventControllerApi,
  TownControllerApi,
  ResponseError,
} from "@client-api"
import { ApiContext } from "../context/ApiContext"
import type { ApiClients } from "../context/ApiContext"
import { toApiError } from "../utils/apiError"
import { createCsrfMiddleware } from "../utils/csrf"

interface ApiProviderProps {
  children: ReactNode
}

/**
 * Wraps an API client with a Proxy that transforms ResponseError
 * into a user-facing Error from the response body or HTTP status.
 */
function wrapApiClient<T extends object>(client: T): T {
  return new Proxy(client, {
    get(target, prop) {
      const value = target[prop as keyof T]
      if (typeof value === "function") {
        return async (...args: unknown[]) => {
          try {
            return await value.apply(target, args)
          } catch (error) {
            if (error instanceof ResponseError) {
              throw await toApiError(error)
            }
            throw error
          }
        }
      }
      return value
    },
  })
}

/**
 * ApiProvider creates and provides all API client instances.
 */
export const ApiProvider = ({ children }: ApiProviderProps) => {
  const clients = useMemo<ApiClients>(() => {
    const baseConfiguration = {
      basePath: import.meta.env.DEV ? "" : (import.meta.env.VITE_API_URL ?? ""),
      credentials: "same-origin" as const,
    }
    const csrfTokenApi = new AuthSessionControllerApi(
      new Configuration(baseConfiguration)
    )
    const config = new Configuration({
      ...baseConfiguration,
      middleware: [createCsrfMiddleware(() => csrfTokenApi.getCsrfToken())],
    })

    // Create all API client instances, wrapped to extract error messages
    return {
      authSessionApi: wrapApiClient(new AuthSessionControllerApi(config)),
      contactApi: wrapApiClient(new ContactControllerApi(config)),
      contractorApi: wrapApiClient(new ContractorControllerApi(config)),
      delayApi: wrapApiClient(new DelayControllerApi(config)),
      fieldDeviceApi: wrapApiClient(new FieldDeviceControllerApi(config)),
      ipdProjectApi: wrapApiClient(new IpdProjectControllerApi(config)),
      notificationHistoryApi: wrapApiClient(
        new NotificationHistoryControllerApi(config)
      ),
      projectApi: wrapApiClient(new ProjectControllerApi(config)),
      roadEventApi: wrapApiClient(new RoadEventControllerApi(config)),
      townApi: wrapApiClient(new TownControllerApi(config)),
    }
  }, [])

  return <ApiContext.Provider value={clients}>{children}</ApiContext.Provider>
}
