import { createContext } from "react"
import {
  AuthSessionControllerApi,
  ContactControllerApi,
  ContractorControllerApi,
  DelayControllerApi,
  FieldDeviceControllerApi,
  IpdProjectControllerApi,
  NotificationHistoryControllerApi,
  ProjectControllerApi,
  RoadEventControllerApi,
  TownControllerApi,
} from "@client-api"

/**
 * API client instances provided by ApiProvider
 */
export interface ApiClients {
  authSessionApi: AuthSessionControllerApi
  contactApi: ContactControllerApi
  contractorApi: ContractorControllerApi
  delayApi: DelayControllerApi
  fieldDeviceApi: FieldDeviceControllerApi
  ipdProjectApi: IpdProjectControllerApi
  notificationHistoryApi: NotificationHistoryControllerApi
  projectApi: ProjectControllerApi
  roadEventApi: RoadEventControllerApi
  townApi: TownControllerApi
}

/**
 * Context for accessing API clients
 */
export const ApiContext = createContext<ApiClients | undefined>(undefined)
