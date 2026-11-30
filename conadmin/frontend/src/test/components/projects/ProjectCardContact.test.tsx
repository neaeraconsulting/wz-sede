import { render, screen } from "@testing-library/react"
import { describe, it, expect } from "vitest"
import ProjectCardContact from "../../../components/projects/ProjectCardContact"
import { makeContact } from "../../fixtures"

describe("ProjectCardContact", () => {
  it("shows the contact type label", () => {
    render(
      <ProjectCardContact
        contact={makeContact({ contactType: { id: 1, name: "CT" } })}
      />
    )
    expect(screen.getByText(`CT:`)).toBeInTheDocument()
  })

  it("renders a mailto link for the contact name with the proper attributes", () => {
    render(
      <ProjectCardContact
        contact={makeContact({
          contact: {
            id: 1,
            firstName: "Mock",
            lastName: "Contact",
            email: "mc@x",
            phone: "123",
          },
        })}
      />
    )

    const link = screen.getByRole("link", { name: "Mock Contact" })
    expect(link).toHaveAttribute("href", "mailto:mc@x")
    expect(link).toHaveAttribute("target", "_blank")
    expect(link).toHaveAttribute("rel", "noopener noreferrer")

    // there should be an <svg> (the envelope icon) inside the link
    expect(link.querySelector("svg")).toBeInTheDocument()
  })

  it("displays the phone number", () => {
    render(
      <ProjectCardContact
        contact={makeContact({
          contact: {
            id: 1,
            firstName: "John",
            lastName: "Doe",
            email: "test@test.com",
            phone: "123-456-7890",
          },
        })}
      />
    )
    expect(screen.getByText("123-456-7890")).toBeInTheDocument()
  })
})
