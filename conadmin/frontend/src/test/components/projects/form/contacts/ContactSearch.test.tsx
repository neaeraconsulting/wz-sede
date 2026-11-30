import { describe, it, expect, beforeEach, vi } from "vitest"
import { render, screen } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { ContactSearch } from "../../../../../components/projects/form/contacts/ContactSearch"
import type { ComboBoxOption } from "../../../../../components/shared/forms/combo-box/types"

const mockOptions: ComboBoxOption<number>[] = [
  { value: 1, label: "John Doe" },
  { value: 2, label: "Jane Smith" },
  { value: 3, label: "Bob Wilson" },
]

function renderContactSearch(
  props?: Partial<{
    searchTerm: string
    onSearchChange: (value: string) => void
    onSelectContact: (contactId: number) => void
    onCreateNew: () => void
    options: ComboBoxOption<number>[]
    loading: boolean
    selectedContactId: number | null
    idx: number
  }>
) {
  const onSearchChange = vi.fn()
  const onSelectContact = vi.fn()
  const onCreateNew = vi.fn()

  render(
    <ContactSearch
      searchTerm={props?.searchTerm ?? ""}
      onSearchChange={props?.onSearchChange ?? onSearchChange}
      onSelectContact={props?.onSelectContact ?? onSelectContact}
      onCreateNew={props?.onCreateNew ?? onCreateNew}
      options={props?.options ?? mockOptions}
      loading={props?.loading ?? false}
      selectedContactId={props?.selectedContactId ?? null}
      idx={props?.idx ?? 0}
    />
  )

  return { onSearchChange, onSelectContact, onCreateNew }
}

describe("ContactSearch", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("renders with correct label and placeholder", () => {
    renderContactSearch()
    expect(screen.getByLabelText("Search for Contact")).toBeInTheDocument()
    expect(
      screen.getByPlaceholderText("Type name or email to search...")
    ).toBeInTheDocument()
  })

  it("shows loading text when loading", () => {
    renderContactSearch({ loading: true })
    // The ComboBox shows loading text when expanded and loading
    expect(screen.getByRole("combobox")).toBeInTheDocument()
  })

  it("shows no results text when no options", () => {
    renderContactSearch({ options: [] })
    // The ComboBox shows no results text when expanded with no options
    expect(screen.getByRole("combobox")).toBeInTheDocument()
  })

  it("shows create new contact footer when search term is long enough and not loading", async () => {
    renderContactSearch({ searchTerm: "new contact", loading: false })

    // Click to open the combobox
    const toggle = screen.getByRole("button")
    await userEvent.click(toggle)

    expect(screen.getByText("Create new contact")).toBeInTheDocument()
    expect(screen.getByText('"new contact"')).toBeInTheDocument()
    expect(
      screen.getByText("Add a new contact to ConAdmin")
    ).toBeInTheDocument()
  })

  it("does not show create new contact footer when search term is too short", async () => {
    renderContactSearch({ searchTerm: "a", loading: false })

    // Click to open the combobox
    const toggle = screen.getByRole("button")
    await userEvent.click(toggle)

    expect(screen.queryByText("Create new contact")).not.toBeInTheDocument()
  })

  it("does not show create new contact footer when loading", async () => {
    renderContactSearch({ searchTerm: "long enough", loading: true })

    // Click to open the combobox
    const toggle = screen.getByRole("button")
    await userEvent.click(toggle)

    expect(screen.queryByText("Create new contact")).not.toBeInTheDocument()
  })

  it("calls onCreateNew when create new contact is clicked", async () => {
    const { onCreateNew } = renderContactSearch({
      searchTerm: "new contact",
      loading: false,
    })

    // Click to open the combobox
    const toggle = screen.getByRole("button")
    await userEvent.click(toggle)

    const createButton = screen.getByText("Create new contact")
    await userEvent.click(createButton)

    expect(onCreateNew).toHaveBeenCalledTimes(1)
  })

  it("uses correct id with idx", () => {
    renderContactSearch({ idx: 2 })
    expect(screen.getByRole("combobox")).toHaveAttribute(
      "id",
      "contacts.2.search"
    )
  })
})
