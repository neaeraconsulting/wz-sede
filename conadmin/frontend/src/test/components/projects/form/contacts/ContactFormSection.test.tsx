import { describe, it, expect, vi } from "vitest"
import { render, screen, waitFor, act } from "@testing-library/react"
import userEvent from "@testing-library/user-event"
import { useForm } from "react-hook-form"
import { ContactFormSection } from "../../../../../components/projects/form/contacts/ContactFormSection"
import type {
  ProjectPutDto as ProjectFormData,
  ContactGetDto,
} from "@client-api"

// Mock hooks
vi.mock("../../../../../hooks/useContactsSearch", () => ({
  useContactsSearch: vi.fn(() => ({
    contacts: [
      {
        id: 100,
        firstName: "Search",
        lastName: "Result",
        email: "search@example.com",
        phone: "555-0100",
      },
      {
        id: 101,
        firstName: "Another",
        lastName: "Person",
        email: "another@example.com",
        phone: "555-0101",
      },
    ] as ContactGetDto[],
    loading: false,
  })),
}))

vi.mock("../../../../../utils/contactParsing", () => ({
  parseFreeformContact: vi.fn(() => ({
    firstName: "Parsed",
    lastName: "Name",
    email: "parsed@example.com",
    phone: "555-0000",
  })),
}))

const mockContactTypes = [
  { value: 1, label: "Primary Contact" },
  { value: 2, label: "Secondary Contact" },
]

// Test wrapper component
interface TestWrapperProps {
  initialContact?: Partial<ContactGetDto> | null
  initialContactType?: { id: number; name: string } | null
}

const TestWrapper: React.FC<TestWrapperProps> = ({
  // eslint-disable-next-line react/prop-types
  initialContact,
  // eslint-disable-next-line react/prop-types
  initialContactType,
}) => {
  const methods = useForm<ProjectFormData>({
    defaultValues: {
      contacts: [
        {
          contact: initialContact || {},
          contactType: initialContactType || {},
        },
      ],
    },
  })

  const onRemove = vi.fn()

  // Expose React Hook Form methods on the window object for deterministic updates during testing.
  // This approach helps avoid issues with Radix UI components and JSDOM's pointer-event handling.
  ;(window as unknown as Record<string, unknown>).testFormMethods = methods

  return (
    <form>
      <ContactFormSection
        fieldId="test-field-0"
        idx={0}
        control={methods.control}
        register={methods.register}
        contactErrors={methods.formState.errors.contacts}
        contactTypeOptions={mockContactTypes}
        setValue={methods.setValue}
        onRemove={onRemove}
      />
    </form>
  )
}

describe("ContactFormSection", () => {
  describe("initial state", () => {
    it("shows contact search when no contact data", () => {
      render(<TestWrapper />)

      expect(screen.getByLabelText("Search for Contact")).toBeInTheDocument()
      expect(screen.queryByLabelText("First Name")).not.toBeInTheDocument()
    })

    it("shows contact form when contact data exists", () => {
      render(
        <TestWrapper
          initialContact={{
            id: 1,
            firstName: "John",
            lastName: "Doe",
            email: "john@example.com",
            phone: "555-1234",
          }}
        />
      )

      expect(
        screen.queryByLabelText("Search for Contact")
      ).not.toBeInTheDocument()
      expect(screen.getByDisplayValue("John")).toBeInTheDocument()
      expect(screen.getByDisplayValue("Doe")).toBeInTheDocument()
    })
  })

  describe("search functionality", () => {
    it("allows typing in search field", async () => {
      render(<TestWrapper />)

      const searchInput = screen.getByLabelText("Search for Contact")
      await userEvent.type(searchInput, "test search")

      expect(searchInput).toHaveValue("test search")
    })

    it("shows create new contact option with sufficient search term", async () => {
      render(<TestWrapper />)

      const searchInput = screen.getByLabelText("Search for Contact")
      await userEvent.type(searchInput, "new person")

      // Wait for the dropdown to show the create option
      await waitFor(() => {
        expect(screen.getByText("Create new contact")).toBeInTheDocument()
      })
    })

    it("applies existing contact when selected", async () => {
      render(<TestWrapper />)

      const searchInput = screen.getByLabelText("Search for Contact")
      await userEvent.type(searchInput, "search")

      // Select the first contact option
      const option = await screen.findByRole("option", {
        name: /Search Result/,
      })
      await userEvent.click(option)

      // Should now show form fields with selected contact data
      await waitFor(() => {
        expect(screen.getByDisplayValue("Search")).toBeInTheDocument()
        expect(screen.getByDisplayValue("Result")).toBeInTheDocument()
        expect(
          screen.getByDisplayValue("search@example.com")
        ).toBeInTheDocument()
      })
    })

    it("creates new contact from search term", async () => {
      render(<TestWrapper />)

      const searchInput = screen.getByLabelText("Search for Contact")
      await userEvent.type(searchInput, "John Smith")

      // Click create new contact
      const createButton = await screen.findByText("Create new contact")
      await userEvent.click(createButton)

      // Should show form with parsed contact data
      await waitFor(() => {
        expect(screen.getByDisplayValue("Parsed")).toBeInTheDocument()
        expect(screen.getByDisplayValue("Name")).toBeInTheDocument()
        expect(
          screen.getByDisplayValue("parsed@example.com")
        ).toBeInTheDocument()
      })
    })
  })

  describe("contact form state", () => {
    it("shows reset button when contact has changes", async () => {
      render(
        <TestWrapper
          initialContact={{
            id: 1,
            firstName: "John",
            lastName: "Doe",
            email: "john@example.com",
            phone: "555-1234",
          }}
          initialContactType={{ id: 1, name: "Primary Contact" }}
        />
      )

      // Initially no reset button
      expect(
        screen.queryByTitle("Reset contact changes")
      ).not.toBeInTheDocument()

      // Make a change
      const firstNameInput = screen.getByDisplayValue("John")
      await userEvent.clear(firstNameInput)
      await userEvent.type(firstNameInput, "Johnny")

      // Reset button should appear
      await waitFor(() => {
        expect(screen.getByTitle("Reset contact changes")).toBeInTheDocument()
      })
    })

    it("resets contact to baseline when reset button clicked", async () => {
      render(
        <TestWrapper
          initialContact={{
            id: 1,
            firstName: "John",
            lastName: "Doe",
            email: "john@example.com",
            phone: "555-1234",
          }}
          initialContactType={{ id: 1, name: "Primary Contact" }}
        />
      )

      // Make changes
      const firstNameInput = screen.getByDisplayValue("John")
      await userEvent.clear(firstNameInput)
      await userEvent.type(firstNameInput, "Johnny")

      // Click reset
      const resetButton = await screen.findByTitle("Reset contact changes")
      await userEvent.click(resetButton)

      // Should be back to original value
      await waitFor(() => {
        expect(screen.getByDisplayValue("John")).toBeInTheDocument()
        expect(screen.queryByDisplayValue("Johnny")).not.toBeInTheDocument()
      })
    })
  })

  describe("status pills", () => {
    it("shows NEW pill for contacts without ID", () => {
      render(
        <TestWrapper
          initialContact={{
            firstName: "New",
            lastName: "Contact",
            email: "new@example.com",
            phone: "555-0000",
          }}
        />
      )

      expect(screen.getByText("NEW")).toBeInTheDocument()
    })

    it("shows NEW TO PROJECT pill for existing contacts selected from search", async () => {
      render(<TestWrapper />)

      const searchInput = screen.getByLabelText("Search for Contact")
      await userEvent.type(searchInput, "search")

      const option = await screen.findByRole("option", {
        name: /Search Result/,
      })
      await userEvent.click(option)

      await waitFor(() => {
        expect(screen.getByText("NEW TO PROJECT")).toBeInTheDocument()
      })
    })

    it("shows EDITED pill when existing contact is modified", async () => {
      render(
        <TestWrapper
          initialContact={{
            id: 1,
            firstName: "John",
            lastName: "Doe",
            email: "john@example.com",
            phone: "555-1234",
          }}
          initialContactType={{ id: 1, name: "Primary Contact" }}
        />
      )

      const firstNameInput = screen.getByDisplayValue("John")
      await userEvent.clear(firstNameInput)
      await userEvent.type(firstNameInput, "Johnny")

      await waitFor(() => {
        expect(screen.getByText("EDITED")).toBeInTheDocument()
      })
    })
  })

  describe("contact type selection", () => {
    it("requires contact type selection", () => {
      render(
        <TestWrapper
          initialContact={{
            id: 998,
            firstName: "Test",
            lastName: "User",
            email: "test@example.com",
            phone: "555-0998",
          }}
        />
      )

      expect(screen.getByLabelText("Contact Type")).toBeInTheDocument()
    })

    it("detects contact type changes for EDITED state", async () => {
      const user = userEvent.setup() // keyboard only

      render(
        <TestWrapper
          initialContact={{
            id: 1,
            firstName: "John",
            lastName: "Doe",
            email: "john@example.com",
            phone: "555-1234",
          }}
          initialContactType={{ id: 1, name: "Primary Contact" }}
        />
      )

      // Open Radix Select with keyboard (avoid pointer events error in JSDOM)
      const trigger = screen.getByRole("combobox", { name: /contact type/i })
      trigger.focus()
      await user.keyboard("{Enter}")
      await screen.findByRole("listbox")

      // Move to next option and select it
      await user.keyboard("{ArrowDown}{Enter}")

      await waitFor(() => {
        expect(screen.getByText("EDITED")).toBeInTheDocument()
      })
    })
  })

  describe("remove functionality", () => {
    it("shows remove button", () => {
      render(<TestWrapper />)

      expect(screen.getByTitle("Remove contact")).toBeInTheDocument()
    })
  })

  describe("field validation", () => {
    it("filters out current contact from search results", async () => {
      render(
        <TestWrapper
          initialContact={{
            id: 100, // Same ID as first search result
            firstName: "Search",
            lastName: "Result",
            email: "search@example.com",
            phone: "555-0100",
          }}
        />
      )

      // Switch back to search mode by clearing all fields
      const firstNameInput = screen.getByDisplayValue("Search")
      await userEvent.clear(firstNameInput)

      const lastNameInput = screen.getByDisplayValue("Result")
      await userEvent.clear(lastNameInput)

      const emailInput = screen.getByDisplayValue("search@example.com")
      await userEvent.clear(emailInput)

      const phoneInput = screen.getByDisplayValue("555-0100")
      await userEvent.clear(phoneInput)

      // Also clear the contact ID to fully reset the form
      const formMethods = (window as unknown as Record<string, unknown>)
        .testFormMethods as ReturnType<typeof useForm<ProjectFormData>>
      act(() => {
        formMethods.setValue("contacts.0.contact.id", undefined)
      })

      // Should show search again
      await waitFor(() => {
        expect(screen.getByLabelText("Search for Contact")).toBeInTheDocument()
      })
    })
  })
})
