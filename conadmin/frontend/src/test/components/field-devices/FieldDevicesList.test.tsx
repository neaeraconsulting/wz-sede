import { screen } from "@testing-library/react"
import { describe, it, expect, vi, beforeEach, Mock } from "vitest"
import userEvent from "@testing-library/user-event"
import { FieldDeviceDto } from "@client-api"

vi.mock("../../../components/field-devices/FieldDeviceCard", () => ({
  default: ({
    device,
    actions,
  }: {
    device: FieldDeviceDto
    actions: React.ReactNode
  }) => (
    <div data-testid={`device-card-${device.id}`}>
      {device.name}
      <div data-testid="card-actions">{actions}</div>
    </div>
  ),
}))

vi.mock(
  "../../../components/field-devices/AssignDeviceToProjectDialog",
  () => ({
    AssignDeviceToProjectDialog: ({
      open,
      device,
    }: {
      open: boolean
      device: { id: string; name: string }
    }) =>
      open ? <div data-testid="assign-dialog-mock">{device.name}</div> : null,
  })
)

vi.mock("../../../hooks/field-devices/useFieldDevicesQuery")
vi.mock("../../../hooks/field-devices/useFieldDeviceQueryParams")

import FieldDeviceList from "../../../components/field-devices/FieldDevicesList"
import { renderWithProviders } from "../../test-utils"
import { makeFieldDevice } from "../../fixtures"
import { useFieldDevicesQuery } from "../../../hooks/field-devices/useFieldDevicesQuery"
import { useFieldDeviceQueryParams } from "../../../hooks/field-devices/useFieldDeviceQueryParams"

const mockUseFieldDevicesQuery = useFieldDevicesQuery as Mock
const mockUseFieldDeviceQueryParams = useFieldDeviceQueryParams as Mock

const defaultQueryParams = {
  params: {
    search: "",
    sort: "name",
    models: [],
    types: [],
    statuses: [],
  },
  update: vi.fn(),
  reset: vi.fn(),
}

const defaultQueryResult = {
  devices: [],
  availableModels: [],
  loading: false,
  error: null,
  refetch: vi.fn(),
}

describe("FieldDevicesList", () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockUseFieldDeviceQueryParams.mockReturnValue(defaultQueryParams)
    mockUseFieldDevicesQuery.mockReturnValue(defaultQueryResult)
  })

  it("calls useFieldDevicesQuery with params from useFieldDeviceQueryParams", () => {
    renderWithProviders(<FieldDeviceList />)
    expect(mockUseFieldDevicesQuery).toHaveBeenCalledWith({
      searchQuery: "",
      sortBy: "name",
      models: [],
      types: [],
      statuses: [],
    })
  })

  it("displays error message when error occurs", () => {
    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      error: new Error("Something went wrong"),
    })
    renderWithProviders(<FieldDeviceList />)
    expect(screen.getByText("Something Went Wrong!")).toBeInTheDocument()
    expect(
      screen.getByText("This is awkward... Please try again later.")
    ).toBeInTheDocument()
  })

  it("displays empty state when no devices", () => {
    renderWithProviders(<FieldDeviceList />)
    expect(screen.getByText("No Unassigned Devices")).toBeInTheDocument()
    expect(
      screen.getByText("You are all caught up! Check back later.")
    ).toBeInTheDocument()
  })

  it("renders device cards when devices exist", () => {
    const devices = [
      makeFieldDevice({ id: "device-1", name: "Device 1" }),
      makeFieldDevice({ id: "device-2", name: "Device 2" }),
    ]

    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      devices,
    })
    renderWithProviders(<FieldDeviceList />)
    expect(screen.getByTestId("device-card-device-1")).toBeInTheDocument()
    expect(screen.getByTestId("device-card-device-2")).toBeInTheDocument()
    expect(screen.getByText("Device 1")).toBeInTheDocument()
    expect(screen.getByText("Device 2")).toBeInTheDocument()
  })

  it("renders assign to project button for each device", () => {
    const devices = [makeFieldDevice({ id: "device-1", name: "Device 1" })]

    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      devices,
    })
    renderWithProviders(<FieldDeviceList />)
    const addButton = screen.getByRole("button", {
      name: /assign to project/i,
    })
    expect(addButton).toBeInTheDocument()
  })

  it("does not offer assignment to a read-only user", () => {
    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      devices: [makeFieldDevice({ id: "device-1", name: "Device 1" })],
    })

    renderWithProviders(<FieldDeviceList />, {
      userCtx: { canEdit: false, roles: [] },
    })

    expect(
      screen.queryByRole("button", { name: /assign to project/i })
    ).not.toBeInTheDocument()
  })

  it("opens dialog when add to project button is clicked", async () => {
    const user = userEvent.setup()
    const devices = [makeFieldDevice({ id: "device-1", name: "Test Device" })]

    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      devices,
    })
    renderWithProviders(<FieldDeviceList />)

    const addButton = screen.getByRole("button", {
      name: /assign to project/i,
    })
    await user.click(addButton)

    expect(screen.getByTestId("assign-dialog-mock")).toBeInTheDocument()
    expect(screen.getAllByText("Test Device")).toHaveLength(2) // One in card, one in dialog
  })

  it("renders search input", () => {
    renderWithProviders(<FieldDeviceList />)
    const searchInput = screen.getByPlaceholderText("Search devices...")
    expect(searchInput).toBeInTheDocument()
  })

  it("does not display error state when devices are loading", () => {
    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      loading: true,
    })
    renderWithProviders(<FieldDeviceList />)
    expect(screen.queryByText("Something Went Wrong!")).not.toBeInTheDocument()
  })

  it("does not display empty state when error exists", () => {
    mockUseFieldDevicesQuery.mockReturnValue({
      ...defaultQueryResult,
      error: new Error("Error"),
    })
    renderWithProviders(<FieldDeviceList />)
    expect(screen.queryByText("No Unassigned Devices")).not.toBeInTheDocument()
  })
})
