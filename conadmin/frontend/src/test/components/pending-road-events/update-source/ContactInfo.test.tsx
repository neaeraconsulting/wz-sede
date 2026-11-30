import { render, screen } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import ContactInfo from "../../../../components/pending-road-events/update-source/ContactInfo"
import { ContactInfoGetDto as Contact } from "@client-api/src"

describe("ContactInfo", () => {
  const mockContact: Contact = {
    firstName: "John",
    lastName: "Doe",
    email: "john.doe@example.com",
    phoneCountryCode: 1,
    phoneAreaCode: 555,
    phoneNumber: "123-4567",
  }

  it("renders contact name with email link", () => {
    render(<ContactInfo contact={mockContact} />)

    expect(screen.getByText("John Doe")).toBeInTheDocument()
    const emailLink = screen.getByRole("link")
    expect(emailLink).toHaveAttribute("href", "mailto:john.doe@example.com")
  })

  it("renders formatted phone number", () => {
    render(<ContactInfo contact={mockContact} />)

    expect(screen.getByText("+1 (555) 123-4567")).toBeInTheDocument()
  })

  it("renders contact without email", () => {
    const contactNoEmail: Contact = {
      ...mockContact,
      email: undefined,
    }

    render(<ContactInfo contact={contactNoEmail} />)

    expect(screen.getByText("John Doe")).toBeInTheDocument()
    expect(screen.queryByRole("link")).not.toBeInTheDocument()
  })

  it("renders phone number without area code", () => {
    const contactSimplePhone: Contact = {
      ...mockContact,
      phoneAreaCode: undefined,
    }

    render(<ContactInfo contact={contactSimplePhone} />)

    expect(screen.getByText("123-4567")).toBeInTheDocument()
  })
})
